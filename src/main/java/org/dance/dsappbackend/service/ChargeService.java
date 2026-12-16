package org.dance.dsappbackend.service;

import jakarta.persistence.EntityNotFoundException;
import org.dance.dsappbackend.dto.MonthlyChargeStudentProjection;
import org.dance.dsappbackend.entity.*;
import org.dance.dsappbackend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ChargeService {
    private final ChargeRepository chargeRepository;
    private final StudentRepository studentRepository;
    private final SubscriptionPlanRepository planRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public ChargeService(
            ChargeRepository chargeRepository,
            StudentRepository studentRepository,
            SubscriptionPlanRepository planRepository,
            GroupRepository groupRepository,
            UserRepository userRepository) {
        this.chargeRepository = chargeRepository;
        this.studentRepository = studentRepository;
        this.planRepository = planRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Long createCharge(Long studentId, Long planId, Long groupId, LocalDate period, String adminUsername) {
        if (period == null) {
            throw new IllegalArgumentException("A calculation period is required.");
        }
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found"));
        if (!student.getUser().isActive()) {
            throw new IllegalArgumentException("Cannot create charge for a deactivated student");
        }

        SubscriptionPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new EntityNotFoundException("Subscription plan not found"));
        if (!plan.isActive()) {
            throw new IllegalArgumentException("It is not possible to apply an archived tariff plan.");
        }

        if (groupId != null) {
            Group group = groupRepository.findById(groupId)
                    .orElseThrow(() -> new EntityNotFoundException("Group not found"));
            if (!group.isActive()) {
                throw new IllegalArgumentException("You cannot create an accrual for an inactive group.");
            }
        }
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new EntityNotFoundException("Admin not found"));
        Charge charge = new Charge();
        charge.setStudentId(studentId);
        charge.setSubscriptionPlanId(planId);
        charge.setGroupId(groupId);
        charge.setAmount(plan.getPrice());
        charge.setPeriod(period.withDayOfMonth(1));
        charge.setPaid(false);
        charge.setCreatedBy(admin.getId());

        return chargeRepository.save(charge).getId();
    }

    @Transactional
    public void deleteCharge(Long id) {
        Charge charge = chargeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Charge not found"));
        if (charge.isPaid()) {
            throw new IllegalArgumentException("Нельзя удалить уже оплаченное начисление");
        }
        chargeRepository.delete(charge);
    }
    @Transactional
    public void createMonthlyCharges(){
        LocalDate period = LocalDate.now().withDayOfMonth(1);
        List<MonthlyChargeStudentProjection> students = chargeRepository.findAllMonthlyChargeStudents(period);
        if (students.isEmpty()) {
            return;
        }
        List<Charge> charges = students.stream()
                .map(s -> {
                    Charge charge = new Charge();
                    charge.setStudentId(s.getStudentId());
                    charge.setGroupId(s.getGroupId());
                    charge.setSubscriptionPlanId(s.getSubscriptionPlanId());
                    charge.setAmount(s.getPrice());
                    charge.setPeriod(period);
                    charge.setPaid(false);
                    return charge;
                })
                .toList();
        chargeRepository.saveAll(charges);
    }
}
