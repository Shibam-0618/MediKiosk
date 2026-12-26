
package com.Aarogya.medikiosk;

public class Doctor {

    private final String id;
    private final String name;
    private final String specialization;
    private final String hospital;
    private final String experience;
    private final String qualification;
    private final String email;

    public Doctor(
            String id,
            String name,
            String specialization,
            String hospital,
            String experience,
            String qualification,
            String email
    ) {
        this.id = id;
        this.name = name;
        this.specialization = specialization;
        this.hospital = hospital;
        this.experience = experience;
        this.qualification = qualification;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getHospital() {
        return hospital;
    }

    public String getExperience() {
        return experience;
    }

    public String getQualification() {
        return qualification;
    }

    public String getEmail() {
        return email;
    }
}
