package org.dance.dsappbackend.service;

import jakarta.persistence.EntityNotFoundException;
import org.dance.dsappbackend.dto.CreateGroupDto;
import org.dance.dsappbackend.dto.GroupDto;
import org.dance.dsappbackend.entity.Branch;
import org.dance.dsappbackend.entity.Group;
import org.dance.dsappbackend.entity.SubscriptionPlan;
import org.dance.dsappbackend.entity.Teacher;
import org.dance.dsappbackend.mapper.GroupMapper;
import org.dance.dsappbackend.repository.GroupRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GroupService {

    private final GroupRepository groupRepository;
    private final GroupMapper groupMapper;
    private final BranchService branchService;
    private final TeacherService teacherService;
    private final SubscriptionPlanService planService;

    public GroupService(GroupRepository groupRepository,
                        GroupMapper groupMapper,
                        BranchService branchService,
                        TeacherService teacherService,
                        SubscriptionPlanService planService) {
        this.groupRepository = groupRepository;
        this.groupMapper = groupMapper;
        this.branchService = branchService;
        this.teacherService = teacherService;
        this.planService = planService;
    }

    public GroupDto findById(Long id){
        return groupMapper.toGroupDto(findEntityById(id));

    }
    public Group findEntityById(Long id){
        return groupRepository.findById(id)
                .orElseThrow(()->new EntityNotFoundException("Group with id=" +id+" not found."));

    }

    public List<GroupDto> findAll(){
        return groupRepository.findAll()
                .stream()
                .map(groupMapper::toGroupDto)
                .toList();
    }
    @Transactional
    public GroupDto create(CreateGroupDto dto){
        Branch branch = branchService.findEntityById(dto.branchId());
        Teacher teacher = resolveActiveTeacher(dto.teacherId());
        Group entity = groupMapper.toGroupEntity(dto,teacher,branch);
        return groupMapper.toGroupDto(groupRepository.save(entity));
    }
    @Transactional
    public void update(Long id, CreateGroupDto dto){
        Group entity = findEntityById(id);
        if(!entity.isActive()) {
            throw new IllegalArgumentException("A deactivated group cannot be edited.");
        }
        Branch branch = branchService.findEntityById(dto.branchId());
        Teacher teacher = resolveActiveTeacher(dto.teacherId());
        entity.setBranch(branch);
        entity.setTeacher(teacher);
        entity.setName(dto.name());
        entity.setAgeRange(dto.ageRange());

        groupRepository.save(entity);
    }
    @Transactional
    public void deactivate(Long id){
        Group group = findEntityById(id);
        if (!group.isActive()) {
            throw new IllegalArgumentException("The group has already been deactivated");
        }
        group.setActive(false);
        group.setTeacher(null);
        groupRepository.save(group);
    }
    @Transactional
    public void restore(Long id){
        Group group = findEntityById(id);
        if (group.isActive()) {
            throw new IllegalArgumentException("The group has already been activated");
        }
        group.setActive(true);
        groupRepository.save(group);
    }
    @Transactional
    public void addSubscriptionPlan(Long groupId, Long planId){
        Group group = findEntityById(groupId);
        SubscriptionPlan plan = planService.findEntityById(planId);
        if(!plan.isActive()) {throw  new IllegalArgumentException("You cannot link an inactive subscription plan.");}
        boolean alreadyExists = group.getSubscriptionPlans().stream().anyMatch(p->p.getId().equals(planId));
        if(alreadyExists){
            throw new IllegalArgumentException("This subscription plan is already linked to a group");
        }
        group.getSubscriptionPlans().add(plan);
        groupRepository.save(group);

    }
    private Teacher resolveActiveTeacher(Long teacherId){
        if(teacherId == null){
            return null;
        }
        Teacher teacher = teacherService.findEntityById(teacherId);
            if (!teacher.getUser().isActive()){
                throw new IllegalArgumentException("Cannot assign a deactivated teacher");
            }
            return teacher;
        }

    }




