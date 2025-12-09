package com.ecom.controller;

import com.ecom.model.Feedback;
import com.ecom.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class FeedbackController {

    @Autowired
    private FeedbackRepository feedbackRepository;

    // User feedback form
    @GetMapping("/user/feedback")
    public String feedbackForm(Model model) {
        model.addAttribute("feedback", new Feedback());
        return "user/feedback";
    }

    // Save feedback
    @PostMapping("/user/feedback")
    public String saveFeedback(@ModelAttribute Feedback feedback, Model model) {
        feedbackRepository.save(feedback);
        model.addAttribute("success", "Thank you for your valuable feedback!");
        model.addAttribute("feedback", new Feedback());
        return "user/feedback";
    }

    // Admin view feedbacks
    @GetMapping("/admin/feedbacks")
    public String viewFeedbacks(Model model) {
        model.addAttribute("feedbacks", feedbackRepository.findAll());
        return "admin/view-feedbacks";
    }

    // Approve feedback
    @GetMapping("/admin/approve-feedback/{id}")
    public String approveFeedback(@PathVariable Long id) {
        Feedback fb = feedbackRepository.findById(id).orElse(null);
        if (fb != null) {
            fb.setApproved(true);
            feedbackRepository.save(fb);
        }
        return "redirect:/admin/feedbacks";
    }

    // Delete feedback
    @GetMapping("/admin/delete-feedback/{id}")
    public String deleteFeedback(@PathVariable Long id) {
        feedbackRepository.deleteById(id);
        return "redirect:/admin/feedbacks";
    }
}
