package org.dance.dsappbackend.service;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityNotFoundException;
import org.dance.dsappbackend.dto.CreateGroupDto;
import org.dance.dsappbackend.dto.GroupDto;
import org.dance.dsappbackend.entity.Branch;
import org.dance.dsappbackend.entity.Group;
import org.dance.dsappbackend.entity.SubscriptionPlan;
import org.dance.dsappbackend.entity.Teacher;
import org.dance.dsappbackend.mapper.GroupMapper;
import org.dance.dsappbackend.repository.BranchRepository;
import org.dance.dsappbackend.repository.GroupRepository;
import org.dance.dsappbackend.repository.SubscriptionPlanRepository;
import org.dance.dsappbackend.repository.TeacherRepository;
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
        Teacher teacher = teacherService.findEntityById(dto.teacherId());
        Group entity = groupMapper.toGroupEntity(dto,teacher,branch);
        return groupMapper.toGroupDto(groupRepository.save(entity));
    }
    @Transactional
    public void update(Long id, CreateGroupDto dto){
        findEntityById(id);
        Branch branch = branchService.findEntityById(dto.branchId());
        Teacher teacher = teacherService.findEntityById(dto.teacherId());
        Group entity = groupMapper.toGroupEntity(dto, teacher, branch);
        entity.setId(id);
        groupRepository.save(entity);
    }
    @Transactional
    public void delete(Long id){
        findEntityById(id);
        groupRepository.deleteById(id);
    }
    @Transactional
    public void addSubscriptionPlan(Long groupId, Long planId){
        Group group = findEntityById(groupId);
        SubscriptionPlan plan = planService.findEntityById(planId);
        if(!plan.isActive()) {throw  new IllegalArgumentException("Нельзя привязать неактивный план подписки");}
        boolean alreadyExists = group.getSubscriptionPlans().stream().anyMatch(p->p.getId().equals(planId));
        if(alreadyExists){
            throw new IllegalArgumentException("Этот план подписки уже привязан к группе");
        }
        group.getSubscriptionPlans().add(plan);
        groupRepository.save(group);

    }

}


