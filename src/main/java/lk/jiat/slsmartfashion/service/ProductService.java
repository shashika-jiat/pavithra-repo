package lk.jiat.slsmartfashion.service;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import lk.jiat.slsmartfashion.dto.ProductDTO;
import lk.jiat.slsmartfashion.entity.*;
import lk.jiat.slsmartfashion.util.AppUtil;
import lk.jiat.slsmartfashion.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ProductService {
    private static final int PAGE_SIZE = 9;
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public String getHomeProducts(int page) {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        Status approved = s.createNamedQuery("Status.findByValue", Status.class)
                .setParameter("value", Status.Type.APPROVED.toString()).getSingleResult();

        long total = s.createQuery("SELECT COUNT(p) FROM Product p WHERE p.status=:status", Long.class)
                .setParameter("status", approved).getSingleResult();

        List<Product> products = s.createQuery("FROM Product p WHERE p.status=:status ORDER BY p.id DESC", Product.class)
                .setParameter("status", approved)
                .setFirstResult(page * PAGE_SIZE)
                .setMaxResults(PAGE_SIZE)
                .getResultList();

        List<ProductDTO> dtos = products.stream().map(this::toListDTO).collect(Collectors.toList());
        s.close();

        res.addProperty("status", true);
        res.add("products", AppUtil.GSON.toJsonTree(dtos));
        res.addProperty("total", total);
        res.addProperty("pageSize", PAGE_SIZE);
        return AppUtil.GSON.toJson(res);
    }

    public String getNewArrivals() {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        Status approved = s.createNamedQuery("Status.findByValue", Status.class)
                .setParameter("value", Status.Type.APPROVED.toString()).getSingleResult();
        List<Product> products = s.createQuery("FROM Product p WHERE p.status=:status ORDER BY p.createdAt DESC", Product.class)
                .setParameter("status", approved)
                .setMaxResults(8)
                .getResultList();
        List<ProductDTO> dtos = products.stream().map(this::toListDTO).collect(Collectors.toList());
        s.close();
        res.add("newArrivals", AppUtil.GSON.toJsonTree(dtos));
        return AppUtil.GSON.toJson(res);
    }

    public String getSingleProduct(int id) {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        Product p = s.find(Product.class, id);
        if (p == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Product not found!");
        } else {
            res.addProperty("status", true);
            res.add("product", AppUtil.GSON.toJsonTree(toDetailDTO(p)));
        }
        s.close();
        return AppUtil.GSON.toJson(res);
    }

    public String advancedSearch(JsonObject req) {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();

        StringBuilder hql = new StringBuilder("FROM Product p WHERE p.status.value = :approved");
        Map<String, Object> params = new HashMap<>();
        params.put("approved", Status.Type.APPROVED.toString());

        if (req.has("keyword") && !req.get("keyword").getAsString().isBlank()) {
            hql.append(" AND (LOWER(p.name) LIKE :kw OR LOWER(p.description) LIKE :kw)");
            params.put("kw", "%" + req.get("keyword").getAsString().toLowerCase() + "%");
        }
        if (req.has("categoryId") && req.get("categoryId").getAsInt() > 0) {
            hql.append(" AND p.category.id = :catId");
            params.put("catId", req.get("categoryId").getAsInt());
        }
        if (req.has("colorId") && req.get("colorId").getAsInt() > 0) {
            hql.append(" AND p.color.id = :colorId");
            params.put("colorId", req.get("colorId").getAsInt());
        }
        if (req.has("sizeId") && req.get("sizeId").getAsInt() > 0) {
            hql.append(" AND p.size.id = :sizeId");
            params.put("sizeId", req.get("sizeId").getAsInt());
        }
        if (req.has("minPrice") && req.has("maxPrice")) {
            hql.append(" AND p.price BETWEEN :minPrice AND :maxPrice");
            params.put("minPrice", req.get("minPrice").getAsDouble());
            params.put("maxPrice", req.get("maxPrice").getAsDouble());
        }
        if (req.has("sort")) {
            switch (req.get("sort").getAsString()) {
                case "price_asc"  -> hql.append(" ORDER BY p.price ASC");
                case "price_desc" -> hql.append(" ORDER BY p.price DESC");
                case "name_asc"   -> hql.append(" ORDER BY p.name ASC");
                case "newest"     -> hql.append(" ORDER BY p.id DESC");
            }
        } else {
            hql.append(" ORDER BY p.id DESC");
        }

        var query = s.createQuery(hql.toString(), Product.class);
        params.forEach(query::setParameter);

        int firstResult = req.has("page") ? req.get("page").getAsInt() * PAGE_SIZE : 0;
        long total = query.getResultList().size();
        query.setFirstResult(firstResult);
        query.setMaxResults(PAGE_SIZE);

        List<ProductDTO> dtos = query.getResultList().stream().map(this::toListDTO).collect(Collectors.toList());
        s.close();

        res.addProperty("status", true);
        res.add("products", AppUtil.GSON.toJsonTree(dtos));
        res.addProperty("total", total);
        res.addProperty("pageSize", PAGE_SIZE);
        return AppUtil.GSON.toJson(res);
    }

    public String basicSearch(String keyword) {
        JsonObject req = new JsonObject();
        req.addProperty("keyword", keyword);
        return advancedSearch(req);
    }

    public String addProduct(ProductDTO dto, HttpServletRequest request) {
        JsonObject res = new JsonObject();
        jakarta.servlet.http.HttpSession _sess = request.getSession(false);
        if (_sess == null || !(_sess.getAttribute("adminId") instanceof Integer)) {
            res.addProperty("status", false);
            res.addProperty("message", "Unauthorized!");
            return AppUtil.GSON.toJson(res);
        }
        if (isBlank(dto.getName())) {
            res.addProperty("status", false);
            res.addProperty("message", "Product name is required!");
            return AppUtil.GSON.toJson(res);
        }
        if (isBlank(dto.getDescription())) {
            res.addProperty("status", false);
            res.addProperty("message", "Description is required!");
            return AppUtil.GSON.toJson(res);
        }
        if (dto.getPrice() <= 0) {
            res.addProperty("status", false);
            res.addProperty("message", "Price must be greater than 0!");
            return AppUtil.GSON.toJson(res);
        }
        if (dto.getQty() <= 0) {
            res.addProperty("status", false);
            res.addProperty("message", "Quantity must be greater than 0!");
            return AppUtil.GSON.toJson(res);
        }

        Session s = HibernateUtil.getSessionFactory().openSession();
        Category cat = s.find(Category.class, dto.getCategoryId());
        Color color = s.find(Color.class, dto.getColorId());
        Size size = s.find(Size.class, dto.getSizeId());
        Status approved = s.createNamedQuery("Status.findByValue", Status.class)
                .setParameter("value", Status.Type.APPROVED.toString()).getSingleResult();

        if (cat == null || color == null || size == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Invalid category, color or size!");
            s.close();
            return AppUtil.GSON.toJson(res);
        }

        Product p = new Product();
        p.setName(dto.getName().trim());
        p.setDescription(dto.getDescription().trim());
        p.setPrice(dto.getPrice());
        p.setQty(dto.getQty());
        p.setDiscount(dto.getDiscount());
        p.setCategory(cat);
        p.setColor(color);
        p.setSize(size);
        p.setStatus(approved);
        p.setImages(new ArrayList<>());

        Transaction tx = s.beginTransaction();
        try {
            s.persist(p);
            tx.commit();
            res.addProperty("status", true);
            res.addProperty("productId", p.getId());
            res.addProperty("message", "Product added successfully!");
        } catch (Exception e) {
            tx.rollback();
            res.addProperty("status", false);
            res.addProperty("message", "Failed to add product!");
        }
        s.close();
        return AppUtil.GSON.toJson(res);
    }

    public String deleteProductImage(int productId, int index) {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        Product p = s.find(Product.class, productId);
        if (p == null || index < 0 || index >= p.getImages().size()) {
            res.addProperty("status", false);
            res.addProperty("message", "Image not found!");
            s.close();
            return AppUtil.GSON.toJson(res);
        }
        p.getImages().remove(index);
        Transaction tx = s.beginTransaction();
        try {
            s.merge(p);
            tx.commit();
            res.addProperty("status", true);
            res.addProperty("message", "Image removed!");
        } catch (Exception e) {
            tx.rollback();
            res.addProperty("status", false);
            res.addProperty("message", "Remove failed!");
        }
        s.close();
        return AppUtil.GSON.toJson(res);
    }

    public String updateProductImages(int productId, List<String> imageUrls) {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        Product p = s.find(Product.class, productId);
        if (p == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Product not found!");
            s.close();
            return AppUtil.GSON.toJson(res);
        }
        p.getImages().addAll(imageUrls);
        Transaction tx = s.beginTransaction();
        try {
            s.merge(p);
            tx.commit();
            res.addProperty("status", true);
            res.addProperty("message", "Images uploaded successfully!");
        } catch (Exception e) {
            tx.rollback();
            res.addProperty("status", false);
            res.addProperty("message", "Image upload failed!");
        }
        s.close();
        return AppUtil.GSON.toJson(res);
    }

    public String getAllProductsAdmin() {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();
        List<ProductDTO> dtos;
        try {
            List<Product> products = s.createQuery(
                "SELECT DISTINCT p FROM Product p " +
                "LEFT JOIN FETCH p.size " +
                "LEFT JOIN FETCH p.color " +
                "LEFT JOIN FETCH p.category " +
                "LEFT JOIN FETCH p.status " +
                "LEFT JOIN FETCH p.images " +
                "ORDER BY p.id DESC", Product.class).getResultList();
            // Convert to DTOs while session is open
            dtos = products.stream().map(this::toDetailDTO).collect(Collectors.toList());
        } finally {
            s.close();
        }
        res.addProperty("status", true);
        res.add("products", AppUtil.GSON.toJsonTree(dtos));
        return AppUtil.GSON.toJson(res);
    }

    public String deleteProduct(int productId, HttpServletRequest request) {
        JsonObject res = new JsonObject();
        jakarta.servlet.http.HttpSession _sess2 = request.getSession(false);
        if (_sess2 == null || !(_sess2.getAttribute("adminId") instanceof Integer)) {
            res.addProperty("status", false);
            res.addProperty("message", "Unauthorized!");
            return AppUtil.GSON.toJson(res);
        }
        Session s = HibernateUtil.getSessionFactory().openSession();
        Product p = s.find(Product.class, productId);
        if (p == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Product not found!");
        } else {
            Transaction tx = s.beginTransaction();
            try {
                // Delete order_item rows that reference this product first
                // to satisfy the foreign key constraint on order_item.product_id
                s.createMutationQuery(
                    "DELETE FROM OrderItem oi WHERE oi.product.id = :pid")
                    .setParameter("pid", productId)
                    .executeUpdate();

                // Remove product images then the product itself
                s.remove(s.contains(p) ? p : s.merge(p));
                tx.commit();
                res.addProperty("status", true);
                res.addProperty("message", "Product deleted!");
            } catch (Exception e) {
                tx.rollback();
                e.printStackTrace();
                res.addProperty("status", false);
                res.addProperty("message", "Delete failed: " + e.getMessage());
            }
        }
        s.close();
        return AppUtil.GSON.toJson(res);
    }

    public String getFilterData() {
        JsonObject res = new JsonObject();
        Session s = HibernateUtil.getSessionFactory().openSession();


        List<Category> cats = s.createQuery("FROM Category c ORDER BY c.name", Category.class).getResultList();
        com.google.gson.JsonArray catArr = new com.google.gson.JsonArray();
        for (Category c : cats) {
            JsonObject o = new JsonObject();
            o.addProperty("id", c.getId());
            o.addProperty("name", c.getName());
            catArr.add(o);
        }

        // Colors
        List<Color> colors = s.createQuery("FROM Color c ORDER BY c.value", Color.class).getResultList();
        com.google.gson.JsonArray colorArr = new com.google.gson.JsonArray();
        for (Color c : colors) {
            JsonObject o = new JsonObject();
            o.addProperty("id", c.getId());
            o.addProperty("value", c.getValue());
            colorArr.add(o);
        }

        // Sizes
        List<Size> sizes = s.createQuery("FROM Size si ORDER BY si.id", Size.class).getResultList();
        com.google.gson.JsonArray sizeArr = new com.google.gson.JsonArray();
        for (Size si : sizes) {
            JsonObject o = new JsonObject();
            o.addProperty("id", si.getId());
            o.addProperty("value", si.getValue());
            sizeArr.add(o);
        }

        Double minPrice = s.createQuery("SELECT MIN(p.price) FROM Product p WHERE p.status.value=:s", Double.class)
                .setParameter("s", Status.Type.APPROVED.toString()).getSingleResult();
        Double maxPrice = s.createQuery("SELECT MAX(p.price) FROM Product p WHERE p.status.value=:s", Double.class)
                .setParameter("s", Status.Type.APPROVED.toString()).getSingleResult();
        s.close();

        res.add("categories", catArr);
        res.add("colors", colorArr);
        res.add("sizes", sizeArr);
        res.addProperty("minPrice", minPrice != null ? minPrice : 0);
        res.addProperty("maxPrice", maxPrice != null ? maxPrice : 100000);
        res.addProperty("status", true);
        return AppUtil.GSON.toJson(res);
    }

    public Product getById(int id) {
        Session s = HibernateUtil.getSessionFactory().openSession();
        Product p = s.find(Product.class, id);
        s.close();
        return p;
    }

    private ProductDTO toListDTO(Product p) {
        ProductDTO dto = new ProductDTO();
        dto.setId(p.getId());
        dto.setName(p.getName());
        dto.setPrice(p.getPrice());
        dto.setFinalPrice(p.getFinalPrice());
        dto.setDiscount(p.getDiscount());
        dto.setQty(p.getQty());
        dto.setImages(p.getImages());
        if (p.getCategory() != null) dto.setCategoryName(p.getCategory().getName());
        if (p.getColor() != null) dto.setColorValue(p.getColor().getValue());
        if (p.getSize() != null) dto.setSizeValue(p.getSize().getValue());
        return dto;
    }

    private ProductDTO toDetailDTO(Product p) {
        ProductDTO dto = toListDTO(p);
        dto.setDescription(p.getDescription());
        if (p.getCategory() != null) { dto.setCategoryId(p.getCategory().getId()); dto.setCategoryName(p.getCategory().getName()); }
        if (p.getColor() != null) { dto.setColorId(p.getColor().getId()); dto.setColorValue(p.getColor().getValue()); }
        if (p.getSize() != null) { dto.setSizeId(p.getSize().getId()); dto.setSizeValue(p.getSize().getValue()); }
        if (p.getStatus() != null) dto.setStatusValue(p.getStatus().getValue());
        if (p.getCreatedAt() != null) dto.setCreatedAt(fmt.format(p.getCreatedAt()));
        return dto;
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}
