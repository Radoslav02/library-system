package com.example.rental_service.service;

import com.example.rental_service.dto.UserInfo;
import com.example.rental_service.feign.UserClient;
import com.example.rental_service.model.Rental;
import com.example.rental_service.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OverdueWorker {

    private final RentalRepository rentalRepository;
    private final UserClient userClient;
    private final EmailService emailService;

    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;

    public OverdueResult processOverdue() {
        OverdueResult result = new OverdueResult();
        if (!emailEnabled) {
            result.setSkipped(true);
            result.setMessage("Email disabled");
            return result;
        }
        LocalDate today = LocalDate.now();
        List<Rental> overdue = rentalRepository.findByDueDateBeforeAndReturnedFalse(today);
        result.setTotalFound(overdue.size());
        for (Rental r : overdue) {
            try {
                UserInfo info = userClient.getUserInfo(r.getUserId());
                if (info != null && info.getEmail() != null) {
                    String subject = "Loan overdue: return book";
                    String text = String.format("Dear %s, your loan for book id %d expired on %s. Please return it.",
                            info.getUsername(), r.getBookId(), r.getDueDate());
                    emailService.sendSimpleMessage(info.getEmail(), subject, text);
                    result.incrementSent();
                } else {
                    result.incrementSkippedMissingEmail();
                }
            } catch (Exception e) {
                result.incrementFailed();
            }
        }
        return result;
    }

    public SendStatus sendSingleOverdue(Long rentalId, String toEmail) {
        if (!emailEnabled) return SendStatus.EMAIL_DISABLED;
        Rental r = rentalRepository.findById(rentalId).orElse(null);
        if (r == null) return SendStatus.NOT_FOUND;
        String subject = "Loan overdue: return book";
        String text = String.format("Dear user, your loan for book id %d expired on %s. Please return it.", r.getBookId(), r.getDueDate());
        try {
            emailService.sendSimpleMessage(toEmail, subject, text);
            return SendStatus.OK;
        } catch (Exception e) {
            return SendStatus.FAILED;
        }
    }

    public static class OverdueResult {
        private boolean skipped;
        private String message;
        private int totalFound;
        private int sent;
        private int failed;
        private int skippedMissingEmail;

        public boolean isSkipped() { return skipped; }
        public void setSkipped(boolean skipped) { this.skipped = skipped; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public int getTotalFound() { return totalFound; }
        public void setTotalFound(int totalFound) { this.totalFound = totalFound; }
        public int getSent() { return sent; }
        public void incrementSent() { this.sent++; }
        public int getFailed() { return failed; }
        public void incrementFailed() { this.failed++; }
        public int getSkippedMissingEmail() { return skippedMissingEmail; }
        public void incrementSkippedMissingEmail() { this.skippedMissingEmail++; }
        public void setSent(int sent) { this.sent = sent; }
        public void setFailed(int failed) { this.failed = failed; }
        public void setSkippedMissingEmail(int skippedMissingEmail) { this.skippedMissingEmail = skippedMissingEmail; }
    }

    public enum SendStatus {
        OK,
        EMAIL_DISABLED,
        NOT_FOUND,
        FAILED
    }
}
