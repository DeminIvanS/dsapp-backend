package org.dance.dsappbackend.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.dance.dsappbackend.dto.CreateTeacherDto;
import org.dance.dsappbackend.dto.CreatedUserDto;
import org.dance.dsappbackend.dto.TeacherDto;
import org.dance.dsappbackend.entity.Teacher;
import org.dance.dsappbackend.entity.User;
import org.dance.dsappbackend.mapper.TeacherMapper;
import org.dance.dsappbackend.repository.GroupRepository;
import org.dance.dsappbackend.repository.TeacherRepository;
import org.dance.dsappbackend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TemporaryPasswordGenerator passwordGenerator;
    private final TeacherMapper teacherMapper;
    private final GroupRepository groupRepository;

    public TeacherService(TeacherRepository teacherRepository, UserRepository userRepository, PasswordEncoder passwordEncoder, TemporaryPasswordGenerator passwordGenerator, TeacherMapper teacherMapper, GroupRepository groupRepository) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordGenerator = passwordGenerator;
        this.teacherMapper = teacherMapper;
        this.groupRepository = groupRepository;
    }

    public TeacherDto findById(Long id) {
        return teacherMapper.toTeacherDto(findEntityById(id));
    }

    public Teacher findEntityById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher with id=" + id + " not found."));

    }

    public List<TeacherDto> findAll() {
        return teacherRepository.findAll()
                .stream()
                .map(teacherMapper::toTeacherDto)
                .toList();
    }

    @Transactional
    public CreatedUserDto createTeacher(CreateTeacherDto dto) {
        String tempPassword = passwordGenerator.generatePassword();
        String passwordHash = passwordEncoder.encode(tempPassword);
        User user = teacherMapper.toUserEntity(dto, passwordHash);
        User savedUser = userRepository.save(user);
        Teacher teacher = teacherMapper.toTeacherEntity(dto, savedUser);
        Teacher savedTeacher = teacherRepository.save(teacher);
        return new CreatedUserDto(savedUser.getUsername(), tempPassword);
    }
    @Transactional
    public void update(Long id, TeacherDto dto) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        updateEntityFromDto(dto,teacher);

        teacherRepository.save(teacher);
    }
    @Transactional
    public void deactivate(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("User not found"));
        if(!teacher.getUser().isActive()){
            throw new IllegalArgumentException("The teacher has already been deactivated");
        }
        if(groupRepository.existsByTeacherIdAndIsActiveTrue(id)){
            throw new IllegalArgumentException("A teacher has been assigned to lead a group; they must first be removed from that role.");
        }
        teacher.getUser().setActive(false);
        teacherRepository.save(teacher);
    }
    @Transactional
    public void restore(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(()-> new EntityNotFoundException("User not found"));
        if(teacher.getUser().isActive()){
            throw new IllegalArgumentException("The teacher has already been activated");
        }
        teacher.getUser().setActive(true);
        teacherRepository.save(teacher);
    }


    public void updateEntityFromDto(TeacherDto dto, Teacher teacher) {
        teacher.setFirstName(dto.firstName());
        teacher.setLastName(dto.lastName());
        teacher.setPatronymic(dto.patronymic());

    }

}
