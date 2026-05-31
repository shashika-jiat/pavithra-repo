package lk.jiat.slsmartfashion.service;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import lk.jiat.slsmartfashion.dto.*;
import lk.jiat.slsmartfashion.entity.*;
import lk.jiat.slsmartfashion.util.AppUtil;
import lk.jiat.slsmartfashion.util.Env;
import lk.jiat.slsmartfashion.util.HibernateUtil;
import lk.jiat.slsmartfashion.util.PayHereUtil;
import lk.jiat.slsmartfashion.validation.Validator;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.text.DecimalFormat;
import java.util.List;
import java.util.stream.Collectors;

public class CheckoutService {

    public String loadCheckoutData(HttpServletRequest request) {
        JsonObject res = new JsonObject();
        User sessionUser = (User) request.getSession(false).getAttribute("user");
        if (sessionUser == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Unauthorized");
            return AppUtil.GSON.toJson(res);
        }

        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            CheckoutDTO dto = new CheckoutDTO();

            // Load latest address
            Address address = s.createQuery(
                    "SELECT a FROM Address a WHERE a.user.id = :uid ORDER BY a.id DESC", Address.class)
                    .setParameter("uid", sessionUser.getId())
                    .setMaxResults(1).uniqueResult();
            if (address != null) {
                UserAddressDTO addrDto = mapAddress(address);
                dto.setUserAddress(addrDto);
            }

            // Load cities
            List<City> cities = s.createQuery("FROM City c ORDER BY c.name ASC", City.class).list();
            dto.setCityList(cities.stream().map(c -> { CityDTO cd = new CityDTO(); cd.setId(c.getId()); cd.setName(c.getName()); return cd; }).collect(Collectors.toList()));


            List<Cart> carts = s.createQuery(
                    "SELECT DISTINCT c FROM Cart c " +
                    "JOIN FETCH c.product p " +
                    "LEFT JOIN FETCH p.size " +
                    "LEFT JOIN FETCH p.color " +
                    "LEFT JOIN FETCH p.category " +
                    "LEFT JOIN FETCH p.images " +
                    "WHERE c.user.id = :uid", Cart.class)
                    .setParameter("uid", sessionUser.getId()).list();
            if (!carts.isEmpty()) {
                List<CartDTO> cartDTOs = carts.stream().map(c -> {
                    CartDTO cd = new CartDTO();
                    cd.setCartId(c.getId());
                    cd.setQty(c.getQty());
                    Product p = c.getProduct();
                    cd.setProductId(p.getId());
                    cd.setProductName(p.getName());
                    cd.setPrice(p.getPrice());
                    cd.setFinalPrice(p.getFinalPrice());
                    cd.setDiscount(p.getDiscount());
                    cd.setImages(p.getImages());
                    return cd;
                }).collect(Collectors.toList());
                dto.setCartList(cartDTOs);
            }

            // Load delivery types
            List<DeliveryType> dts = s.createQuery("FROM DeliveryType d", DeliveryType.class).list();
            dto.setDeliveryTypes(dts.stream().map(d -> { DeliveryTypeDTO dtd = new DeliveryTypeDTO(); dtd.setId(d.getId()); dtd.setName(d.getName()); dtd.setPrice(d.getPrice()); return dtd; }).collect(Collectors.toList()));

            dto.setStatus(true);
            res.add("checkoutData", AppUtil.GSON.toJsonTree(dto));
            res.addProperty("status", true);
        } catch (Exception e) {
            e.printStackTrace();
            res.addProperty("status", false);
            res.addProperty("message", "Failed to load checkout data");
        } finally {
            s.close();
        }
        return AppUtil.GSON.toJson(res);
    }

    public String processCheckout(CheckoutRequestDTO dto, HttpServletRequest request) {
        JsonObject res = new JsonObject();
        User sessionUser = (User) request.getSession(false).getAttribute("user");
        if (sessionUser == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Session expired!");
            return AppUtil.GSON.toJson(res);
        }

        Session s = HibernateUtil.getSessionFactory().openSession();
        try {
            User user = s.find(User.class, sessionUser.getId());
            Address address = null;

            if (dto.isCurrentAddress()) {
                address = s.createQuery("FROM Address a WHERE a.user=:user AND a.isPrimary=true", Address.class)
                        .setParameter("user", user).getSingleResultOrNull();
                if (address == null) {
                    res.addProperty("status", false);
                    res.addProperty("message", "No primary address found. Please add an address!");
                    s.close();
                    return AppUtil.GSON.toJson(res);
                }
            } else {
                if (dto.getLineOne() == null || dto.getLineOne().isBlank()) {
                    res.addProperty("status", false);
                    res.addProperty("message", "Address line one is required!");
                    s.close();
                    return AppUtil.GSON.toJson(res);
                }
                City city = s.find(City.class, Integer.parseInt(dto.getCitySelect()));
                if (city == null) {
                    res.addProperty("status", false);
                    res.addProperty("message", "Invalid city!");
                    s.close();
                    return AppUtil.GSON.toJson(res);
                }
                // Reset old primary
                Address oldPrimary = s.createQuery("FROM Address a WHERE a.user=:user AND a.isPrimary=true", Address.class)
                        .setParameter("user", user).getSingleResultOrNull();
                Transaction tx = s.beginTransaction();
                if (oldPrimary != null) { oldPrimary.setPrimary(false); s.merge(oldPrimary); }
                address = new Address();
                address.setUser(user);
                address.setLineOne(dto.getLineOne());
                address.setLineTwo(dto.getLineTwo() != null ? dto.getLineTwo() : "");
                address.setCity(city);
                address.setPostalCode(dto.getPostalCode() != null ? dto.getPostalCode() : "00000");
                address.setMobile(dto.getMobile() != null ? dto.getMobile() : "");
                address.setPrimary(true);
                s.persist(address);
                tx.commit();
            }

            // Create order
            Order order = createOrder(user, address, s);
            PayHereDTO payHere = buildPayHereDTO(order, user, address, s);

            res.addProperty("status", true);
            res.add("PayHere", AppUtil.GSON.toJsonTree(payHere));
        } catch (Exception e) {
            e.printStackTrace();
            res.addProperty("status", false);
            res.addProperty("message", "Checkout failed: " + e.getMessage());
        } finally {
            s.close();
        }
        return AppUtil.GSON.toJson(res);
    }

    private Order createOrder(User user, Address address, Session s) {
        DeliveryType dt = s.createNamedQuery("DeliveryType.findByName", DeliveryType.class)
                .setParameter("name", address.getCity().getName().equalsIgnoreCase("Colombo")
                        ? DeliveryType.Value.WITHIN_CITY.toString()
                        : DeliveryType.Value.OUT_OF_CITY.toString())
                .getSingleResult();
        Status pending = s.createNamedQuery("Status.findByValue", Status.class)
                .setParameter("value", Status.Type.PENDING.toString()).getSingleResult();

        List<Cart> carts = s.createQuery(
                "SELECT DISTINCT c FROM Cart c " +
                "JOIN FETCH c.product p " +
                "LEFT JOIN FETCH p.size " +
                "LEFT JOIN FETCH p.color " +
                "LEFT JOIN FETCH p.category " +
                "WHERE c.user = :user", Cart.class)
                .setParameter("user", user).getResultList();

        double total = carts.stream().mapToDouble(c -> c.getProduct().getFinalPrice() * c.getQty()).sum() + dt.getPrice();

        Order order = new Order();
        order.setUser(user);
        order.setDeliveryType(dt);
        order.setStatus(pending);
        order.setTotalAmount(total);
        order.setPayhereOrderId("ORD" + System.currentTimeMillis());

        Transaction tx = s.beginTransaction();
        s.persist(order);
        for (Cart c : carts) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(c.getProduct());
            oi.setQty(c.getQty());
            oi.setPrice(c.getProduct().getFinalPrice());
            s.persist(oi);
        }
        tx.commit();
        return order;
    }

    private PayHereDTO buildPayHereDTO(Order order, User user, Address address, Session s) {
        List<OrderItem> items = s.createQuery("FROM OrderItem oi WHERE oi.order=:order", OrderItem.class)
                .setParameter("order", order).getResultList();

        StringBuilder itemNames = new StringBuilder();
        for (OrderItem oi : items) {
            if (itemNames.length() > 0) itemNames.append(", ");
            itemNames.append(oi.getProduct().getName()).append(" x").append(oi.getQty());
        }

        String orderId = order.getPayhereOrderId();
        double amount = order.getTotalAmount();
        String hash = PayHereUtil.generateHash(orderId, amount, AppUtil.MAIN_APP_CURRENCY);

        // app.url = http://localhost:8080/slsmartfashion  (for return/cancel - browser follows these)
        // app.public.url = ngrok URL (for notify - PayHere server calls this, must be public)
        String localUrl  = Env.get("app.url");
        String publicUrl = Env.get("app.public.url");
        boolean hasNgrok = publicUrl != null && !publicUrl.contains("YOUR_NGROK") && !publicUrl.isBlank();
        String notifyBase = hasNgrok ? publicUrl : localUrl;

        PayHereDTO dto = new PayHereDTO();
        dto.setSandbox(true);
        dto.setMerchantId(PayHereUtil.getMerchantId());
        dto.setReturnURL(localUrl + "/checkout.html?status=success");
        dto.setCancelURL(localUrl + "/checkout.html?status=cancel");
        dto.setNotifyURL(notifyBase + "/api/payments/notify");
        dto.setOrderId(orderId);
        dto.setItems(itemNames.toString());
        dto.setAmount(new DecimalFormat("0.00").format(amount));
        dto.setCurrency(AppUtil.MAIN_APP_CURRENCY);
        dto.setHash(hash);
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setPhone(address.getMobile());
        dto.setAddress(address.getLineOne());
        dto.setCity(address.getCity().getName());
        dto.setCountry(AppUtil.APP_COUNTRY);
        return dto;
    }

    private UserAddressDTO mapAddress(Address address) {
        UserAddressDTO dto = new UserAddressDTO();
        dto.setId(address.getId());
        dto.setLineOne(address.getLineOne());
        dto.setLineTwo(address.getLineTwo());
        dto.setPostalCode(address.getPostalCode());
        dto.setMobile(address.getMobile());
        dto.setPrimary(address.isPrimary());
        if (address.getCity() != null) {
            CityDTO cityDto = new CityDTO();
            cityDto.setId(address.getCity().getId());
            cityDto.setName(address.getCity().getName());
            dto.setCity(cityDto);
        }
        if (address.getUser() != null) {
            UserDTO userDto = new UserDTO();
            userDto.setFirstName(address.getUser().getFirstName());
            userDto.setLastName(address.getUser().getLastName());
            dto.setUser(userDto);
        }
        return dto;
    }
}
