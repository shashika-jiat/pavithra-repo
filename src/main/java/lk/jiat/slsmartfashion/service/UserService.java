package lk.jiat.slsmartfashion.service;

import com.google.gson.JsonObject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lk.jiat.slsmartfashion.dto.UserDTO;
import lk.jiat.slsmartfashion.entity.Status;
import lk.jiat.slsmartfashion.entity.User;
import lk.jiat.slsmartfashion.mail.PasswordResetMail;
import lk.jiat.slsmartfashion.mail.VerificationMail;
import lk.jiat.slsmartfashion.provider.MailServiceProvider;
import lk.jiat.slsmartfashion.util.AppUtil;
import lk.jiat.slsmartfashion.util.Env;
import lk.jiat.slsmartfashion.util.HibernateUtil;
import lk.jiat.slsmartfashion.validation.Validator;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;

public class UserService {


    private Status getStatusByValue(Session s, String value) {

        Number id = (Number) s.createNativeQuery("SELECT id FROM status WHERE value = :value", Number.class)
                .setParameter("value", value)
                .getSingleResult();
        return s.get(Status.class, id.intValue());
    }

    public String register(UserDTO dto) {
        JsonObject res = new JsonObject();
        boolean status = false;
        String message;

        if (isBlank(dto.getFirstName())) {
            message = "First name is required!";
        } else if (isBlank(dto.getLastName())) {
            message = "Last name is required!";
        } else if (!isValidEmail(dto.getEmail())) {
            message = "Please provide a valid email address!";
        } else if (!isValidPassword(dto.getPassword())) {
            message = "Password must be 8+ characters with uppercase, lowercase, digit and special character!";
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            try {
                User existing = s.createNamedQuery("User.getByEmail", User.class)
                        .setParameter("email", dto.getEmail()).getSingleResultOrNull();
                if (existing != null) {
                    message = "This email is already registered!";
                } else {
                    User user = new User();
                    user.setFirstName(dto.getFirstName().trim());
                    user.setLastName(dto.getLastName().trim());
                    user.setEmail(dto.getEmail().trim().toLowerCase());
                    user.setPassword(dto.getPassword());
                    String code = AppUtil.generateVerificationCode();
                    user.setVerificationCode(code);


                    Status pending = getStatusByValue(s, Status.Type.PENDING.toString());
                    user.setStatus(pending);

                    Transaction tx = s.beginTransaction();
                    try {
                        s.persist(user);
                        tx.commit();
                        MailServiceProvider.getInstance().sendMail(new VerificationMail(user.getEmail(), code));
                        status = true;
                        message = "Account created! A verification code has been sent to your email.";
                    } catch (Exception e) {
                        tx.rollback();
                        e.printStackTrace();
                        message = "Registration failed. Please try again!";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "Registration error. Please try again!";
            } finally {
                s.close();
            }
        }
        res.addProperty("status", status);
        res.addProperty("message", message);
        return AppUtil.GSON.toJson(res);
    }

    public String verifyAccount(UserDTO dto) {
        JsonObject res = new JsonObject();
        boolean status = false;
        String message;

        if (!isValidEmail(dto.getEmail())) {
            message = "Invalid email address!";
        } else if (dto.getVerificationCode() == null || !dto.getVerificationCode().matches(Validator.VERIFICATION_CODE_VALIDATION)) {
            message = "Please enter a valid 6-digit verification code!";
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            try {
                User user = s.createQuery("FROM User u WHERE u.email=:email AND u.verificationCode=:code", User.class)
                        .setParameter("email", dto.getEmail())
                        .setParameter("code", dto.getVerificationCode())
                        .getSingleResultOrNull();
                if (user == null) {
                    message = "Invalid verification code or email!";
                } else {
                    // Compare by value string — avoids ClassCastException
                    if (Status.Type.VERIFIED.toString().equals(user.getStatus().getValue())) {
                        message = "Account is already verified!";
                    } else {
                        Status verified = getStatusByValue(s, Status.Type.VERIFIED.toString());
                        user.setStatus(verified);
                        user.setVerificationCode("");
                        Transaction tx = s.beginTransaction();
                        try {
                            s.merge(user);
                            tx.commit();
                            status = true;
                            message = "Account verified successfully! You can now login.";
                        } catch (Exception e) {
                            tx.rollback();
                            e.printStackTrace();
                            message = "Verification failed. Please try again!";
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "Verification error. Please try again!";
            } finally {
                s.close();
            }
        }
        res.addProperty("status", status);
        res.addProperty("message", message);
        return AppUtil.GSON.toJson(res);
    }

    public String login(UserDTO dto, HttpServletRequest request) {
        JsonObject res = new JsonObject();
        boolean status = false;
        String message;

        if (!isValidEmail(dto.getEmail())) {
            message = "Please provide a valid email!";
        } else if (isBlank(dto.getPassword())) {
            message = "Password is required!";
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            try {
                User user = s.createNamedQuery("User.getByEmail", User.class)
                        .setParameter("email", dto.getEmail().trim().toLowerCase()).getSingleResultOrNull();
                if (user == null) {
                    message = "Account not found! Please register first.";
                } else if (!user.getPassword().equals(dto.getPassword())) {
                    message = "Invalid email or password!";
                } else {
                    // Compare by string value — no ClassCastException possible
                    if (!Status.Type.VERIFIED.toString().equals(user.getStatus().getValue())) {
                        message = "Your account is not verified. Please check your email for the verification code.";
                    } else {
                        HttpSession session = request.getSession();
                        session.setAttribute("user", user);
                        status = true;
                        message = "Login successful!";
                        res.addProperty("isAdmin", user.isAdmin());
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "Login error. Please try again!";
            } finally {
                s.close();
            }
        }
        res.addProperty("status", status);
        res.addProperty("message", message);
        return AppUtil.GSON.toJson(res);
    }

    public String forgotPassword(String email) {
        JsonObject res = new JsonObject();
        boolean status = false;
        String message;

        if (!isValidEmail(email)) {
            message = "Please provide a valid email address!";
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            try {
                User user = s.createNamedQuery("User.getByEmail", User.class)
                        .setParameter("email", email.trim().toLowerCase()).getSingleResultOrNull();
                if (user == null) {
                    status = true;
                    message = "If this email is registered, a reset link has been sent.";
                } else {
                    String token = AppUtil.generateResetToken();
                    user.setResetToken(token);
                    user.setResetTokenExpiry(LocalDateTime.now().plusHours(1));
                    Transaction tx = s.beginTransaction();
                    try {
                        s.merge(user);
                        tx.commit();
                        String resetLink = Env.get("app.url") + "/reset-password.html?token=" + token;
                        MailServiceProvider.getInstance().sendMail(new PasswordResetMail(user.getEmail(), resetLink));
                        status = true;
                        message = "If this email is registered, a reset link has been sent.";
                    } catch (Exception e) {
                        tx.rollback();
                        e.printStackTrace();
                        message = "Failed to process request. Please try again!";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "Error processing request. Please try again!";
            } finally {
                s.close();
            }
        }
        res.addProperty("status", status);
        res.addProperty("message", message);
        return AppUtil.GSON.toJson(res);
    }

    public String resetPassword(String token, String newPassword) {
        JsonObject res = new JsonObject();
        boolean status = false;
        String message;

        if (token == null || token.isBlank()) {
            message = "Invalid reset token!";
        } else if (!isValidPassword(newPassword)) {
            message = "Password must be 8+ characters with uppercase, lowercase, digit and special character!";
        } else {
            Session s = HibernateUtil.getSessionFactory().openSession();
            try {
                User user = s.createQuery("FROM User u WHERE u.resetToken=:token", User.class)
                        .setParameter("token", token).getSingleResultOrNull();
                if (user == null) {
                    message = "Invalid or expired reset link!";
                } else if (user.getResetTokenExpiry() == null || LocalDateTime.now().isAfter(user.getResetTokenExpiry())) {
                    message = "Reset link has expired. Please request a new one!";
                } else {
                    user.setPassword(newPassword);
                    user.setResetToken(null);
                    user.setResetTokenExpiry(null);
                    Transaction tx = s.beginTransaction();
                    try {
                        s.merge(user);
                        tx.commit();
                        status = true;
                        message = "Password reset successfully! You can now login.";
                    } catch (Exception e) {
                        tx.rollback();
                        e.printStackTrace();
                        message = "Failed to reset password. Please try again!";
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                message = "Error processing request. Please try again!";
            } finally {
                s.close();
            }
        }
        res.addProperty("status", status);
        res.addProperty("message", message);
        return AppUtil.GSON.toJson(res);
    }

    public String getProfile(HttpServletRequest request) {
        JsonObject res = new JsonObject();
        HttpSession httpSession = request.getSession(false);
        User sessionUser = (httpSession != null) ? (User) httpSession.getAttribute("user") : null;
        if (sessionUser == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Not logged in!");
            return AppUtil.GSON.toJson(res);
        }
        Session s = HibernateUtil.getSessionFactory().openSession();
        User user = s.find(User.class, sessionUser.getId());
        s.close();

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setProfileImage(user.getProfileImage());
        dto.setAdmin(user.isAdmin());

        res.addProperty("status", true);
        res.add("user", AppUtil.GSON.toJsonTree(dto));
        return AppUtil.GSON.toJson(res);
    }

    public String updateProfile(UserDTO dto, HttpServletRequest request) {
        JsonObject res = new JsonObject();
        HttpSession httpSession = request.getSession(false);
        User sessionUser = (httpSession != null) ? (User) httpSession.getAttribute("user") : null;
        if (sessionUser == null) {
            res.addProperty("status", false);
            res.addProperty("message", "Session expired!");
            return AppUtil.GSON.toJson(res);
        }
        if (isBlank(dto.getFirstName()) || isBlank(dto.getLastName())) {
            res.addProperty("status", false);
            res.addProperty("message", "Name fields are required!");
            return AppUtil.GSON.toJson(res);
        }
        Session s = HibernateUtil.getSessionFactory().openSession();
        User user = s.find(User.class, sessionUser.getId());
        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        Transaction tx = s.beginTransaction();
        try {
            s.merge(user);
            tx.commit();
            request.getSession().setAttribute("user", user);
            res.addProperty("status", true);
            res.addProperty("message", "Profile updated successfully!");
        } catch (Exception e) {
            tx.rollback();
            res.addProperty("status", false);
            res.addProperty("message", "Update failed!");
        } finally {
            s.close();
        }
        return AppUtil.GSON.toJson(res);
    }


    private boolean isBlank(String s) { return s == null || s.isBlank(); }
    private boolean isValidEmail(String e) { return e != null && e.matches(Validator.EMAIL_VALIDATION); }
    private boolean isValidPassword(String p) { return p != null && p.matches(Validator.PASSWORD_VALIDATION); }
}
