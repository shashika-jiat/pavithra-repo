package lk.jiat.slsmartfashion.service;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lk.jiat.slsmartfashion.dto.CartDTO;
import lk.jiat.slsmartfashion.entity.Cart;
import lk.jiat.slsmartfashion.entity.Product;
import lk.jiat.slsmartfashion.entity.User;
import lk.jiat.slsmartfashion.util.AppUtil;
import lk.jiat.slsmartfashion.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CartService {

    public String addToCart(String productIdStr, String qtyStr, HttpServletRequest request) {
        JsonObject res = new JsonObject();
        boolean status = false;
        String message;

        int productId, qty;
        try {
            productId = Integer.parseInt(productIdStr);
            qty = Integer.parseInt(qtyStr);
        } catch (NumberFormatException e) {
            res.addProperty("status", false);
            res.addProperty("message", "Invalid product or quantity!");
            return AppUtil.GSON.toJson(res);
        }
        if (qty <= 0) {
            res.addProperty("status", false);
            res.addProperty("message", "Quantity must be at least 1!");
            return AppUtil.GSON.toJson(res);
        }

        Session s = HibernateUtil.getSessionFactory().openSession();
        Product product = s.find(Product.class, productId);
        if (product == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Product not found!");
            s.close();
            return AppUtil.GSON.toJson(res);
        }
        if (product.getQty() < qty) {
            res.addProperty("status", false);
            res.addProperty("message", "Insufficient stock! Only " + product.getQty() + " available.");
            s.close();
            return AppUtil.GSON.toJson(res);
        }
        s.close();

        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");

        if (sessionUser == null) {
            // Session cart (guest)
            List<Cart> sessionCart = getSessionCart(session);
            boolean found = false;
            for (Cart c : sessionCart) {
                if (c.getProduct().getId() == productId) {
                    int newQty = c.getQty() + qty;
                    if (newQty > product.getQty()) {
                        res.addProperty("status", false);
                        res.addProperty("message", "Cannot add more. Max available: " + product.getQty());
                        return AppUtil.GSON.toJson(res);
                    }
                    c.setQty(newQty);
                    found = true;
                    break;
                }
            }
            if (!found) {
                Cart cart = new Cart();
                cart.setId(sessionCart.size() + 1);
                Session ps = HibernateUtil.getSessionFactory().openSession();
                cart.setProduct(ps.find(Product.class, productId));
                ps.close();
                cart.setQty(qty);
                sessionCart.add(cart);
            }
            session.setAttribute("sessionCart", sessionCart);
            status = true;
            message = "Item added to cart!";
        } else {
            // DB cart (logged in)
            mergeSessionCart(session, sessionUser);
            Session hs = HibernateUtil.getSessionFactory().openSession();
            Product dbProduct = hs.find(Product.class, productId);
            User dbUser = hs.find(User.class, sessionUser.getId());

            Cart existing = hs.createQuery("FROM Cart c WHERE c.user=:user AND c.product=:product", Cart.class)
                    .setParameter("user", dbUser).setParameter("product", dbProduct).getSingleResultOrNull();

            Transaction tx = hs.beginTransaction();
            try {
                if (existing != null) {
                    int newQty = existing.getQty() + qty;
                    if (newQty > dbProduct.getQty()) {
                        message = "Cannot add more. Max available: " + dbProduct.getQty();
                    } else {
                        existing.setQty(newQty);
                        hs.merge(existing);
                        tx.commit();
                        status = true;
                        message = "Cart updated!";
                    }
                } else {
                    Cart cart = new Cart();
                    cart.setUser(dbUser);
                    cart.setProduct(dbProduct);
                    cart.setQty(qty);
                    hs.persist(cart);
                    tx.commit();
                    status = true;
                    message = "Item added to cart!";
                }
            } catch (Exception e) {
                tx.rollback();
                message = "Failed to update cart!";
            }
            hs.close();
        }
        res.addProperty("status", status);
        res.addProperty("message", message);
        return AppUtil.GSON.toJson(res);
    }

    public String getCartItems(HttpServletRequest request) {
        JsonObject res = new JsonObject();
        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");

        List<CartDTO> cartDTOs;

        if (sessionUser == null) {
            List<Cart> sessionCart = getSessionCart(session);
            cartDTOs = sessionCart.stream().map(this::toDTO).collect(Collectors.toList());
        } else {
            mergeSessionCart(session, sessionUser);
            Session s = HibernateUtil.getSessionFactory().openSession();
            try {
                User dbUser = s.find(User.class, sessionUser.getId());

                List<Cart> carts = s.createQuery(
                    "SELECT DISTINCT c FROM Cart c " +
                    "JOIN FETCH c.product p " +
                    "LEFT JOIN FETCH p.size " +
                    "LEFT JOIN FETCH p.color " +
                    "LEFT JOIN FETCH p.category " +
                    "LEFT JOIN FETCH p.images " +
                    "WHERE c.user = :user", Cart.class)
                    .setParameter("user", dbUser)
                    .getResultList();

                cartDTOs = carts.stream().map(this::toDTO).collect(Collectors.toList());
            } finally {
                s.close();
            }
        }

        res.addProperty("status", true);
        res.add("cartList", AppUtil.GSON.toJsonTree(cartDTOs));
        res.addProperty("itemCount", cartDTOs.size());
        return AppUtil.GSON.toJson(res);
    }

    public String removeCartItem(int cartId, HttpServletRequest request) {
        JsonObject res = new JsonObject();
        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");

        if (sessionUser == null) {
            List<Cart> sessionCart = getSessionCart(session);
            sessionCart.removeIf(c -> c.getId() == cartId);
            session.setAttribute("sessionCart", sessionCart);
            res.addProperty("status", true);
            res.addProperty("message", "Item removed!");
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            Cart cart = s.find(Cart.class, cartId);
            if (cart == null) {
                res.addProperty("status", false);
                res.addProperty("message", "Item not found!");
            } else if (cart.getUser().getId() != sessionUser.getId()) {
                res.addProperty("status", false);
                res.addProperty("message", "Unauthorized!");
            } else {
                Transaction tx = s.beginTransaction();
                try {
                    s.remove(cart);
                    tx.commit();
                    res.addProperty("status", true);
                    res.addProperty("message", "Item removed!");
                } catch (Exception e) {
                    tx.rollback();
                    res.addProperty("status", false);
                    res.addProperty("message", "Failed to remove item!");
                }
            }
            s.close();
        }
        return AppUtil.GSON.toJson(res);
    }

    public String updateCartItem(int cartId, int qty, HttpServletRequest request) {
        JsonObject res = new JsonObject();
        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");

        if (qty <= 0) {
            return removeCartItem(cartId, request);
        }

        if (sessionUser == null) {
            List<Cart> sessionCart = getSessionCart(session);
            for (Cart c : sessionCart) {
                if (c.getId() == cartId) {
                    c.setQty(qty);
                    break;
                }
            }
            session.setAttribute("sessionCart", sessionCart);
            res.addProperty("status", true);
            res.addProperty("message", "Cart updated!");
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            Cart cart = s.find(Cart.class, cartId);
            if (cart == null || cart.getUser().getId() != sessionUser.getId()) {
                res.addProperty("status", false);
                res.addProperty("message", "Cart item not found!");
            } else {
                Transaction tx = s.beginTransaction();
                try {
                    cart.setQty(qty);
                    s.merge(cart);
                    tx.commit();
                    res.addProperty("status", true);
                    res.addProperty("message", "Cart updated!");
                } catch (Exception e) {
                    tx.rollback();
                    res.addProperty("status", false);
                    res.addProperty("message", "Update failed!");
                }
            }
            s.close();
        }
        return AppUtil.GSON.toJson(res);
    }

    private void mergeSessionCart(HttpSession session, User sessionUser) {
        List<Cart> sessionCart = getSessionCart(session);
        if (sessionCart == null || sessionCart.isEmpty()) return;

        Session s = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = s.beginTransaction();
        try {
            User user = s.find(User.class, sessionUser.getId());
            for (Cart c : sessionCart) {
                Product product = s.find(Product.class, c.getProduct().getId());
                if (product == null) continue;
                Cart existing = s.createQuery("FROM Cart c WHERE c.user=:user AND c.product=:product", Cart.class)
                        .setParameter("user", user).setParameter("product", product).getSingleResultOrNull();
                if (existing != null) {
                    existing.setQty(Math.min(existing.getQty() + c.getQty(), product.getQty()));
                    s.merge(existing);
                } else {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    newCart.setProduct(product);
                    newCart.setQty(c.getQty());
                    s.persist(newCart);
                }
            }
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
        }
        s.close();
        session.setAttribute("sessionCart", null);
    }

    @SuppressWarnings("unchecked")
    private List<Cart> getSessionCart(HttpSession session) {
        Object cart = session.getAttribute("sessionCart");
        if (cart == null) {
            List<Cart> newCart = new ArrayList<>();
            session.setAttribute("sessionCart", newCart);
            return newCart;
        }
        return (List<Cart>) cart;
    }

    private CartDTO toDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setCartId(cart.getId());
        Product p = cart.getProduct();
        dto.setProductId(p.getId());
        dto.setProductName(p.getName());
        dto.setPrice(p.getPrice());
        dto.setFinalPrice(p.getFinalPrice());
        dto.setDiscount(p.getDiscount());
        dto.setQty(cart.getQty());
        dto.setAvailableQty(p.getQty());
        dto.setImages(p.getImages());
        if (p.getSize() != null) dto.setSizeValue(p.getSize().getValue());
        if (p.getColor() != null) dto.setColorValue(p.getColor().getValue());
        return dto;
    }
}
