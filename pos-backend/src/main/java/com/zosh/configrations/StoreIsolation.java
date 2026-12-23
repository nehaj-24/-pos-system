package com.zosh.configrations;

import com.zosh.domain.UserRole;
import com.zosh.modal.*;
import com.zosh.repository.StoreRepository;
import com.zosh.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Map;

/** Stops users of one store from reading or changing another store's data. */
@ControllerAdvice
@RequiredArgsConstructor
public class StoreIsolation extends RequestBodyAdviceAdapter
        implements HandlerInterceptor, WebMvcConfigurer {

    private final EntityManager em;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this);
    }

    // Checks the IDs in the address
    @Override
    @SuppressWarnings("unchecked")
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws IOException {
        if (!(handler instanceof HandlerMethod method)) return true;

        String path = request.getRequestURI().substring(request.getContextPath().length())
                .replaceAll("/+$", "");
        User user = currentUser();
        if (user == null) {
            return path.startsWith("/users/") ? deny(response) : true;
        }
        if (user.getRole() == UserRole.ROLE_ADMIN) return true;

        // Pages that show or change data for every store: super admin only
        boolean adminOnly = path.startsWith("/users/")
                || path.equals("/api/users/customer")
                || path.equals("/api/users/cashier")
                || path.startsWith("/api/subscriptions/admin")
                || path.matches("/api/subscriptions/[^/]+/(activate|payment-status)")
                || path.matches("/api/stores/[^/]+/moderate")
                || (request.getMethod().equals("GET")
                && (path.equals("/api/stores") || path.equals("/api/refunds")
                || path.equals("/api/shift-reports")));
        if (adminOnly) return deny(response);

        Long own = storeOf(user);
        Map<String, String> ids = (Map<String, String>)
                request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        String controller = method.getBeanType().getSimpleName().replace("Controller", "");

        if (ids != null) {
            for (Map.Entry<String, String> entry : ids.entrySet()) {
                String kind = entry.getKey().equals("id") ? controller : entry.getKey();
                if (!allowed(kind, entry.getValue(), own)) return deny(response);
            }
        }
        for (String name : new String[]{"storeId", "branchId", "customerId", "cashierId"}) {
            if (!allowed(name, request.getParameter(name), own)) return deny(response);
        }
        return true;
    }

    // Checks the IDs inside the data being saved
    @Override
    public boolean supports(MethodParameter parameter, Type type,
                            Class<? extends HttpMessageConverter<?>> converter) {
        return true;
    }

    @Override
    public Object afterBodyRead(Object body, HttpInputMessage message, MethodParameter parameter,
                                Type type, Class<? extends HttpMessageConverter<?>> converter) {
        User user = currentUser();
        if (user == null || user.getRole() == UserRole.ROLE_ADMIN) return body;

        Long own = storeOf(user);
        BeanWrapperImpl data = new BeanWrapperImpl(body);
        for (String name : new String[]{"storeId", "branchId", "productId", "categoryId",
                "orderId", "shiftReportId"}) {
            require(name, read(data, name), own);
        }
        require("storeId", read(data, "store.id"), own);
        require("branchId", read(data, "branch.id"), own);
        require("customerId", read(data, "customer.id"), own);
        if (body instanceof Customer) require("customerId", read(data, "id"), own);

        if (read(data, "items") instanceof Iterable<?> items) {
            for (Object item : items) {
                require("productId", read(new BeanWrapperImpl(item), "productId"), own);
            }
        }
        if (read(data, "role") == UserRole.ROLE_ADMIN) forbidden();
        return body;
    }

    private Object read(BeanWrapperImpl data, String name) {
        try {
            return data.isReadableProperty(name) ? data.getPropertyValue(name) : null;
        } catch (org.springframework.beans.BeansException e) {
            return null; // the parent object is empty
        }
    }

    private void require(String kind, Object id, Long own) {
        if (id != null && !allowed(kind, id.toString(), own)) forbidden();
    }

    private void forbidden() {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This belongs to another store");
    }

    private boolean allowed(String kind, String value, Long own) {
        if (value == null || value.isBlank()) return true;
        long id;
        try {
            id = Long.parseLong(value);
        } catch (NumberFormatException e) {
            return true; // Spring rejects it later
        }

        Store store = null;
        switch (kind) {
            case "Store", "storeId" -> store = em.find(Store.class, id);
            case "Branch", "branchId" -> {
                Branch b = em.find(Branch.class, id);
                if (b == null) return true;
                store = b.getStore();
            }
            case "Product", "productId" -> {
                Product p = em.find(Product.class, id);
                if (p == null) return true;
                store = p.getStore();
            }
            case "Category", "categoryId" -> {
                Category c = em.find(Category.class, id);
                if (c == null) return true;
                store = c.getStore();
            }
            case "Customer", "customerId" -> {
                Customer c = em.find(Customer.class, id);
                if (c == null) return true;
                store = c.getStore();
            }
            case "Order", "orderId" -> {
                Order o = em.find(Order.class, id);
                if (o == null) return true;
                store = o.getBranch() == null ? null : o.getBranch().getStore();
            }
            case "Inventory" -> {
                Inventory i = em.find(Inventory.class, id);
                if (i == null) return true;
                store = i.getBranch().getStore();
            }
            case "Refund" -> {
                Refund r = em.find(Refund.class, id);
                if (r == null) return true;
                store = r.getBranch() == null ? null : r.getBranch().getStore();
            }
            case "ShiftReport", "shiftReportId" -> {
                ShiftReport s = em.find(ShiftReport.class, id);
                if (s == null) return true;
                store = s.getBranch() == null ? null : s.getBranch().getStore();
            }
            case "cashierId", "employeeId", "userId" -> {
                User u = em.find(User.class, id);
                if (u == null) return true;
                return own != null && own.equals(storeOf(u));
            }
            case "storeAdminId" -> store = storeRepository.findByStoreAdminId(id);
            case "subscriptionId" -> {
                Subscription s = em.find(Subscription.class, id);
                if (s == null) return true;
                store = s.getStore();
            }
            default -> {
                return true; // not store data, for example a subscription plan
            }
        }
        return store != null && own != null && own.equals(store.getId());
    }

    private Long storeOf(User user) {
        if (user.getStore() != null) return user.getStore().getId();
        if (user.getBranch() != null && user.getBranch().getStore() != null) {
            return user.getBranch().getStore().getId();
        }
        Store owned = storeRepository.findByStoreAdminId(user.getId());
        return owned == null ? null : owned.getId();
    }

    private User currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken) return null;
        return userRepository.findByEmail(auth.getName());
    }

    private boolean deny(HttpServletResponse response) throws IOException {
        response.setStatus(403);
        response.setContentType("application/json");
        response.getWriter().write("{\"message\":\"This belongs to another store\"}");
        return false;
    }
}