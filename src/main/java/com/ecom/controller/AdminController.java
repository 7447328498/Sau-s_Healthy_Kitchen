package com.ecom.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.ecom.model.Category;
import com.ecom.model.Feedback;
import com.ecom.model.Product;
import com.ecom.model.ProductOrder;
import com.ecom.model.UserDtls;
import com.ecom.model.DeliveryTracking;
import com.ecom.service.CartService;
import com.ecom.service.CategoryService;
import com.ecom.service.FeedbackService;
import com.ecom.service.OrderService;
import com.ecom.service.ProductService;
import com.ecom.service.UserService;
import com.ecom.service.DeliveryTrackingService;
import com.ecom.util.CommonUtil;
import com.ecom.util.OrderStatus;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private CategoryService categoryService;
    @Autowired private ProductService productService;
    @Autowired private UserService userService;
    @Autowired private CartService cartService;
    @Autowired private OrderService orderService;
    @Autowired private DeliveryTrackingService trackingService;
    @Autowired private CommonUtil commonUtil;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private FeedbackService feedbackService;

    // -------------------- COMMON MODEL ATTRIBUTES --------------------
    @ModelAttribute
    public void getUserDetails(Principal p, Model m) {
        if (p != null) {
            UserDtls user = userService.getUserByEmail(p.getName());
            m.addAttribute("user", user);
            m.addAttribute("countCart", cartService.getCountCart(user.getId()));
        }
        m.addAttribute("categorys", categoryService.getAllActiveCategory());
    }

    // -------------------- DASHBOARD --------------------
    @GetMapping("/")
    public String index() {
        return "admin/index";
    }

    // -------------------- CATEGORY MANAGEMENT --------------------
    @GetMapping("/category")
    public String category(Model m,
                           @RequestParam(defaultValue = "0") Integer pageNo,
                           @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Category> page = categoryService.getAllCategorPagination(pageNo, pageSize);
        m.addAttribute("categorys", page.getContent());
        m.addAttribute("pageNo", page.getNumber());
        m.addAttribute("pageSize", pageSize);
        m.addAttribute("totalElements", page.getTotalElements());
        m.addAttribute("totalPages", page.getTotalPages());
        m.addAttribute("isFirst", page.isFirst());
        m.addAttribute("isLast", page.isLast());
        return "admin/category";
    }

    @PostMapping("/saveCategory")
    public String saveCategory(@ModelAttribute Category category,
                               @RequestParam("file") MultipartFile file,
                               HttpSession session) throws IOException {
        String imageName = (file != null && !file.isEmpty()) ? file.getOriginalFilename() : "default.jpg";
        category.setImageName(imageName);

        if (categoryService.existCategory(category.getName())) {
            session.setAttribute("errorMsg", "Category Name already exists");
        } else {
            Category saved = categoryService.saveCategory(category);
            if (ObjectUtils.isEmpty(saved)) session.setAttribute("errorMsg", "Not saved! Internal server error");
            else {
                uploadFile(file, "category_img");
                session.setAttribute("succMsg", "Saved successfully");
            }
        }
        return "redirect:/admin/category";
    }

    @GetMapping("/deleteCategory/{id}")
    public String deleteCategory(@PathVariable int id, HttpSession session) {
        Boolean deleted = categoryService.deleteCategory(id);
        session.setAttribute(deleted ? "succMsg" : "errorMsg",
                deleted ? "Category deleted successfully" : "Something went wrong on server");
        return "redirect:/admin/category";
    }

    @GetMapping("/loadEditCategory/{id}")
    public String loadEditCategory(@PathVariable int id, Model m) {
        m.addAttribute("category", categoryService.getCategoryById(id));
        return "admin/edit_category";
    }

    @PostMapping("/updateCategory")
    public String updateCategory(@ModelAttribute Category category,
                                 @RequestParam("file") MultipartFile file,
                                 HttpSession session) throws IOException {
        Category old = categoryService.getCategoryById(category.getId());
        old.setName(category.getName());
        old.setIsActive(category.getIsActive());
        old.setImageName(file.isEmpty() ? old.getImageName() : file.getOriginalFilename());

        Category updated = categoryService.saveCategory(old);
        if (!ObjectUtils.isEmpty(updated)) {
            uploadFile(file, "category_img");
            session.setAttribute("succMsg", "Category updated successfully");
        } else session.setAttribute("errorMsg", "Something went wrong on server");

        return "redirect:/admin/loadEditCategory/" + category.getId();
    }

    // -------------------- PRODUCT MANAGEMENT --------------------
    @GetMapping("/loadAddProduct")
    public String loadAddProduct(Model m) {
        m.addAttribute("categories", categoryService.getAllCategory());
        return "admin/add_product";
    }

    @PostMapping("/saveProduct")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam("file") MultipartFile image,
                              HttpSession session) throws IOException {
        product.setImage(image.isEmpty() ? "default.jpg" : image.getOriginalFilename());
        product.setDiscount(0);
        product.setDiscountPrice(product.getPrice());

        Product saved = productService.saveProduct(product);
        if (!ObjectUtils.isEmpty(saved)) {
            uploadFile(image, "product_img");
            session.setAttribute("succMsg", "Product saved successfully");
        } else session.setAttribute("errorMsg", "Something went wrong on server");

        return "redirect:/admin/loadAddProduct";
    }

    @GetMapping("/products")
    public String loadViewProduct(Model m,
                                  @RequestParam(defaultValue = "") String ch,
                                  @RequestParam(defaultValue = "0") Integer pageNo,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<Product> page = (ch != null && !ch.isEmpty()) ?
                productService.searchProductPagination(pageNo, pageSize, ch) :
                productService.getAllProductsPagination(pageNo, pageSize);

        m.addAttribute("products", page.getContent());
        m.addAttribute("pageNo", page.getNumber());
        m.addAttribute("pageSize", pageSize);
        m.addAttribute("totalElements", page.getTotalElements());
        m.addAttribute("totalPages", page.getTotalPages());
        m.addAttribute("isFirst", page.isFirst());
        m.addAttribute("isLast", page.isLast());
        return "admin/products";
    }

    @GetMapping("/deleteProduct/{id}")
    public String deleteProduct(@PathVariable int id, HttpSession session) {
        Boolean deleted = productService.deleteProduct(id);
        session.setAttribute(deleted ? "succMsg" : "errorMsg",
                deleted ? "Product deleted successfully" : "Something went wrong on server");
        return "redirect:/admin/products";
    }

    @GetMapping("/editProduct/{id}")
    public String editProduct(@PathVariable int id, Model m) {
        m.addAttribute("product", productService.getProductById(id));
        m.addAttribute("categories", categoryService.getAllCategory());
        return "admin/edit_product";
    }

    @PostMapping("/updateProduct")
    public String updateProduct(@ModelAttribute Product product,
                                @RequestParam("file") MultipartFile image,
                                HttpSession session) {

        if (product.getDiscount() < 0 || product.getDiscount() > 100) {
            session.setAttribute("errorMsg", "Invalid discount value");
        } else {
            Product updated = productService.updateProduct(product, image);
            session.setAttribute(!ObjectUtils.isEmpty(updated) ? "succMsg" : "errorMsg",
                    !ObjectUtils.isEmpty(updated) ? "Product updated successfully" : "Something went wrong on server");
        }
        return "redirect:/admin/editProduct/" + product.getId();
    }

    // -------------------- USER MANAGEMENT --------------------
    @GetMapping("/users")
    public String getAllUsers(Model m, @RequestParam Integer type) {
        List<UserDtls> users = (type == 1) ? userService.getUsers("ROLE_USER") : userService.getUsers("ROLE_ADMIN");
        m.addAttribute("userType", type);
        m.addAttribute("users", users);
        return "admin/users";
    }

    @GetMapping("/updateSts")
    public String updateUserAccountStatus(@RequestParam Boolean status,
                                          @RequestParam Integer id,
                                          @RequestParam Integer type,
                                          HttpSession session) {
        Boolean updated = userService.updateAccountStatus(id, status);
        session.setAttribute(updated ? "succMsg" : "errorMsg",
                updated ? "Account status updated" : "Something went wrong on server");
        return "redirect:/admin/users?type=" + type;
    }

    // -------------------- ORDER MANAGEMENT --------------------
    @GetMapping("/orders")
    public String getAllOrders(Model m,
                               @RequestParam(defaultValue = "0") Integer pageNo,
                               @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<ProductOrder> page = orderService.getAllOrdersPagination(pageNo, pageSize);
        m.addAttribute("orders", page.getContent());
        m.addAttribute("srch", false);
        m.addAttribute("pageNo", page.getNumber());
        m.addAttribute("pageSize", pageSize);
        m.addAttribute("totalElements", page.getTotalElements());
        m.addAttribute("totalPages", page.getTotalPages());
        m.addAttribute("isFirst", page.isFirst());
        m.addAttribute("isLast", page.isLast());
        return "admin/orders";
    }

    @PostMapping("/update-order-status")
    public String updateOrderStatus(@RequestParam Integer id,
                                    @RequestParam Integer st,
                                    HttpSession session) {

        String status = null;
        for (OrderStatus os : OrderStatus.values()) {
            if (os.getId().equals(st)) {
                status = os.getName();
                break;
            }
        }

        ProductOrder updatedOrder = orderService.updateOrderStatus(id, status);
        if (updatedOrder != null) trackingService.addTracking(updatedOrder.getOrderId(), status);

        try {
            commonUtil.sendMailForProductOrder(updatedOrder, status);
        } catch (Exception e) {
            e.printStackTrace();
        }

        session.setAttribute(!ObjectUtils.isEmpty(updatedOrder) ? "succMsg" : "errorMsg",
                !ObjectUtils.isEmpty(updatedOrder) ? "Status Updated" : "Status not updated");

        return "redirect:/admin/orders";
    }

    @PostMapping("/order/update-status")
    @ResponseBody
    public String ajaxUpdateOrderStatus(@RequestParam Integer orderId,
                                        @RequestParam String status) {
        try {
            ProductOrder updatedOrder = orderService.updateOrderStatus(orderId, status);
            if (updatedOrder != null) {
                trackingService.addTracking(updatedOrder.getOrderId(), status);
                try { commonUtil.sendMailForProductOrder(updatedOrder, status); } catch (Exception e) { e.printStackTrace(); }
                return "success";
            }
        } catch (Exception e) { e.printStackTrace(); }
        return "error";
    }

    @GetMapping("/search-order")
    public String searchProduct(@RequestParam String orderId, Model m, HttpSession session,
                                @RequestParam(defaultValue = "0") Integer pageNo,
                                @RequestParam(defaultValue = "10") Integer pageSize) {

        if (orderId != null && !orderId.isEmpty()) {
            ProductOrder order = orderService.getOrdersByOrderId(orderId.trim());
            if (ObjectUtils.isEmpty(order)) {
                session.setAttribute("errorMsg", "Incorrect order ID");
                m.addAttribute("orderDtls", null);
            } else m.addAttribute("orderDtls", order);
            m.addAttribute("srch", true);
        } else {
            Page<ProductOrder> page = orderService.getAllOrdersPagination(pageNo, pageSize);
            m.addAttribute("orders", page.getContent());
            m.addAttribute("srch", false);
            m.addAttribute("pageNo", page.getNumber());
            m.addAttribute("pageSize", pageSize);
            m.addAttribute("totalElements", page.getTotalElements());
            m.addAttribute("totalPages", page.getTotalPages());
            m.addAttribute("isFirst", page.isFirst());
            m.addAttribute("isLast", page.isLast());
        }
        return "admin/orders";
    }

    // -------------------- DELIVERY TRACKING --------------------
    @GetMapping("/track-order")
    public String trackOrderForm() { return "admin/track-order"; }

    @PostMapping("/track-order")
    public String trackOrderResult(@RequestParam String orderId, Model m, HttpSession session) {
        ProductOrder order = orderService.getOrdersByOrderId(orderId);
        if (order == null) {
            session.setAttribute("errorMsg", "Order ID not found!");
            return "redirect:/admin/track-order";
        }
        List<DeliveryTracking> trackingHistory = trackingService.getTrackingHistory(orderId);
        m.addAttribute("order", order);
        m.addAttribute("trackingHistory", trackingHistory);
        return "admin/track-order-result";
    }

    // -------------------- ADMIN PROFILE MANAGEMENT --------------------
    @GetMapping("/add-admin")
    public String loadAdminAdd() { return "admin/add_admin"; }

    @PostMapping("/save-admin")
    public String saveAdmin(@ModelAttribute UserDtls user,
                            @RequestParam("img") MultipartFile file,
                            HttpSession session) throws IOException {
        user.setProfileImage(file.isEmpty() ? "default.jpg" : file.getOriginalFilename());
        UserDtls saved = userService.saveAdmin(user);
        if (!ObjectUtils.isEmpty(saved)) {
            uploadFile(file, "profile_img");
            session.setAttribute("succMsg", "Registered successfully");
        } else session.setAttribute("errorMsg", "Something went wrong on server");
        return "redirect:/admin/add-admin";
    }

    @GetMapping("/profile")
    public String profile() { return "admin/profile"; }

    @PostMapping("/update-profile")
    public String updateProfile(@ModelAttribute UserDtls user,
                                @RequestParam MultipartFile img,
                                HttpSession session) {
        UserDtls updated = userService.updateUserProfile(user, img);
        session.setAttribute(ObjectUtils.isEmpty(updated) ? "errorMsg" : "succMsg",
                ObjectUtils.isEmpty(updated) ? "Profile not updated" : "Profile updated successfully");
        return "redirect:/admin/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String newPassword,
                                 @RequestParam String currentPassword,
                                 Principal p,
                                 HttpSession session) {
        UserDtls user = commonUtil.getLoggedInUserDetails(p);
        if (passwordEncoder.matches(currentPassword, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(newPassword));
            UserDtls updated = userService.updateUser(user);
            session.setAttribute(ObjectUtils.isEmpty(updated) ? "errorMsg" : "succMsg",
                    ObjectUtils.isEmpty(updated) ? "Password not updated!" : "Password updated successfully");
        } else session.setAttribute("errorMsg", "Current password incorrect");
        return "redirect:/admin/profile";
    }

    // -------------------- FEEDBACK MANAGEMENT --------------------
    @GetMapping("/view-feedbacks")
    public String viewFeedbacks(Model model) {
        model.addAttribute("feedbacks", feedbackService.getAllFeedbacks());
        return "admin/view-feedbacks";
    }

    // -------------------- REPORTS MANAGEMENT --------------------
    @GetMapping("/reports")
    public String reportsHome() { return "admin/reports"; }

    @GetMapping("/reports/{reportName}")
    public String reportByName(@PathVariable String reportName) { return "admin/reports-" + reportName; }

    // -------------------- FILE UPLOAD UTILITY --------------------
    private void uploadFile(MultipartFile file, String folderName) throws IOException {
        if (file != null && !file.isEmpty()) {
            File saveDir = new ClassPathResource("static/img").getFile();
            Path path = Paths.get(saveDir.getAbsolutePath() + File.separator + folderName + File.separator + file.getOriginalFilename());
            Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
        }
    }
    @GetMapping("/login")
    public String adminLogin() {
        return "admin_login"; // maps to admin_login.html
    }
}
