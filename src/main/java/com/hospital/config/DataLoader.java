package com.hospital.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.hospital.model.Admin;
import com.hospital.model.Department;
import com.hospital.model.Doctor;
import com.hospital.repository.AdminRepository;
import com.hospital.repository.DepartmentRepository;
import com.hospital.repository.DoctorRepository;

// Runs one time when the project starts.
// It adds the first admin and some sample data if the database is empty.
@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Override
    public void run(String... args) {

        if (adminRepository.count() == 0) {
            Admin admin = new Admin();
            admin.setName("System Admin");
            admin.setPhone("01700000000");
            admin.setEmail("admin@hospital.com");
            admin.setUsername("admin");
            admin.setPassword("admin123");
            adminRepository.save(admin);
        }

        if (departmentRepository.count() == 0) {
            Department cardiology = new Department();
            cardiology.setName("Cardiology");
            cardiology.setDescription("Heart related treatment");
            departmentRepository.save(cardiology);

            Department medicine = new Department();
            medicine.setName("Medicine");
            medicine.setDescription("General medicine and fever");
            departmentRepository.save(medicine);

            Department orthopedics = new Department();
            orthopedics.setName("Orthopedics");
            orthopedics.setDescription("Bone and joint problems");
            departmentRepository.save(orthopedics);

            Doctor d1 = new Doctor();
            d1.setName("Rahman Khan");
            d1.setPhone("01711111111");
            d1.setEmail("rahman@hospital.com");
            d1.setSpecialization("Heart Specialist");
            d1.setFee(800.0);
            d1.setDepartment(cardiology);
            doctorRepository.save(d1);

            Doctor d2 = new Doctor();
            d2.setName("Nusrat Jahan");
            d2.setPhone("01722222222");
            d2.setEmail("nusrat@hospital.com");
            d2.setSpecialization("Physician");
            d2.setFee(500.0);
            d2.setDepartment(medicine);
            doctorRepository.save(d2);

            Doctor d3 = new Doctor();
            d3.setName("Karim Hossain");
            d3.setPhone("01733333333");
            d3.setEmail("karim@hospital.com");
            d3.setSpecialization("Bone Specialist");
            d3.setFee(700.0);
            d3.setDepartment(orthopedics);
            doctorRepository.save(d3);
        }
    }
}
