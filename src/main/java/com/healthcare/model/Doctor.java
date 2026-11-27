package com.healthcare.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

/**
 * Concrete implementation of Doctor user.
 * Encapsulates clinical credentials, specialization, fee, and schedule attributes.
 */
public class Doctor extends User {
    private String specialization;
    private int experience;
    private String qualifications = "MBBS, MD";
    private String photoUrl;
    private BigDecimal consultationFee = BigDecimal.valueOf(500.00);
    private String roomNumber;
    private String bio;

    // Derived/Transient fields for UI display & analytics
    private double averageRating;
    private int totalReviews;
    private String nextAvailableSlot;

    public Doctor() {
        setRole(Role.DOCTOR);
    }

    public Doctor(Integer id, String name, String email, String passwordHash, Timestamp createdAt,
                  String specialization, int experience, BigDecimal consultationFee) {
        super(id, name, email, passwordHash, Role.DOCTOR, createdAt);
        this.specialization = specialization;
        this.experience = experience;
        this.consultationFee = consultationFee;
    }

    /** Name with exactly one "Dr." prefix, for display. */
    public String getDisplayName() {
        return com.healthcare.util.DoctorNames.withTitle(getName());
    }

    @Override
    public String getDashboardPath() {
        return "/doctor/dashboard";
    }

    @Override
    public List<String> getPermissions() {
        return Arrays.asList(
                "SCHEDULE_MANAGE",
                "PATIENT_RECORDS_VIEW",
                "PATIENT_RECORDS_UPDATE",
                "APPOINTMENT_ACTION",
                "FEEDBACK_VIEW"
        );
    }

    // Getters and Setters
    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public double getRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    public int getReviewCount() {
        return totalReviews;
    }

    public void setTotalReviews(int totalReviews) {
        this.totalReviews = totalReviews;
    }

    public int getExperienceYears() {
        return experience;
    }

    public String getQualifications() {
        return qualifications != null ? qualifications : "MBBS, MD";
    }

    public void setQualifications(String qualifications) {
        this.qualifications = qualifications;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public String getNextAvailableSlot() {
        return nextAvailableSlot;
    }

    public void setNextAvailableSlot(String nextAvailableSlot) {
        this.nextAvailableSlot = nextAvailableSlot;
    }

    public boolean isHasNextSlot() {
        return nextAvailableSlot != null && !nextAvailableSlot.trim().isEmpty();
    }

    /**
     * Extracts real doctor initials, correctly ignoring any "Dr." / "Dr " prefix.
     * e.g., "Dr. Sarah Jenkins" -> "SJ", "Dr. Marcus Vance" -> "MV"
     */
    public String getInitials() {
        String n = getName();
        if (n == null || n.trim().isEmpty()) return "MD";
        n = n.trim();
        if (n.startsWith("Dr.") || n.startsWith("dr.")) {
            n = n.substring(3).trim();
        } else if (n.startsWith("Dr ") || n.startsWith("dr ")) {
            n = n.substring(3).trim();
        }
        String[] parts = n.split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) return "MD";
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
    }

    /**
     * Maps specialty to pastel theme for card panel background.
     */
    public String getSpecialtyTheme() {
        if (specialization == null) return "peach";
        String s = specialization.toLowerCase().trim();
        if (s.contains("derma")) return "peach";
        if (s.contains("pediatric")) return "sage";
        if (s.contains("neuro")) return "slate";
        if (s.contains("cardio")) return "rose";
        if (s.contains("ortho")) return "sand";
        return "peach";
    }
}
