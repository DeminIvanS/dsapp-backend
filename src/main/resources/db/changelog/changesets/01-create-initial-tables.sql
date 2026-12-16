--liquibase formatted sql
drop table if exists users,
branches,
price_list_items,
teachers,
students,
halls,
groups,
group_subscriptions,
student_groups,
schedule_templates,
classes,
attendance,
charges,
payments,
payment_charges CASCADE;

CREATE TABLE if not exists users (
                       id BIGSERIAL PRIMARY KEY,
                       login VARCHAR(100) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       is_active BOOLEAN NOT NULL DEFAULT TRUE,
                       should_change_password boolean not null default false,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE if not exists branches (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(100) NOT NULL,
                        address VARCHAR(255) NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS subscription_plans (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        price NUMERIC(10, 2) NOT NULL,
                        billing_mode VARCHAR(10) NOT NULL,
                        is_active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE if not exists teachers (
                        id BIGSERIAL PRIMARY KEY,
                        user_id BIGINT NOT NULL UNIQUE,
                        first_name VARCHAR(100) NOT NULL,
                        last_name VARCHAR(100) NOT NULL,
                        patronymic VARCHAR(100),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_teachers_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE if not exists students (
                        id BIGSERIAL PRIMARY KEY,
                        user_id BIGINT NOT NULL UNIQUE,
                        first_name VARCHAR(100) NOT NULL,
                        last_name VARCHAR(100) NOT NULL,
                        patronymic VARCHAR(100),
                        birth_date DATE NOT NULL,
                        parent_name VARCHAR(255) NOT NULL,
                        phone VARCHAR(20) NOT NULL,
                        referral_source VARCHAR(255),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE if not exists halls (
                        id BIGSERIAL PRIMARY KEY,
                        branch_id BIGINT NOT NULL,
                        name VARCHAR(100) NOT NULL,
                        description VARCHAR(255),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_halls_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE RESTRICT
);

CREATE TABLE if not exists groups (
                        id BIGSERIAL PRIMARY KEY,
                        branch_id BIGINT NOT NULL,
                        teacher_id BIGINT,
                        name VARCHAR(100) NOT NULL,
                        age_range VARCHAR(50),
                        is_active BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_groups_branch FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE RESTRICT,
                        CONSTRAINT fk_groups_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT
);

CREATE TABLE if not exists student_groups (
                                student_id BIGINT NOT NULL,
                                group_id BIGINT NOT NULL,
                                PRIMARY KEY (student_id, group_id),
                                CONSTRAINT fk_sg_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
                                CONSTRAINT fk_sg_group FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE
);

CREATE TABLE if not exists schedule_templates (
                                    id BIGSERIAL PRIMARY KEY,
                                    group_id BIGINT NOT NULL,
                                    teacher_id BIGINT NOT NULL,
                                    hall_id BIGINT NOT NULL,
                                    day_of_week VARCHAR(15) NOT NULL,
                                    start_time TIME NOT NULL,
                                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                    CONSTRAINT fk_st_group FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE RESTRICT,
                                    CONSTRAINT fk_st_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT,
                                    CONSTRAINT fk_st_hall FOREIGN KEY (hall_id) REFERENCES halls(id) ON DELETE RESTRICT
);

CREATE TABLE if not exists classes (
                         id BIGSERIAL PRIMARY KEY,
                         template_id BIGINT,
                         group_id BIGINT NOT NULL,
                         teacher_id BIGINT NOT NULL,
                         hall_id BIGINT NOT NULL,
                         class_date DATE NOT NULL,
                         start_time TIME NOT NULL,
                         is_cancelled BOOLEAN NOT NULL DEFAULT FALSE,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         CONSTRAINT fk_classes_template FOREIGN KEY (template_id) REFERENCES schedule_templates(id) ON DELETE SET NULL,
                         CONSTRAINT fk_classes_group FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE RESTRICT,
                         CONSTRAINT fk_classes_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id) ON DELETE RESTRICT,
                         CONSTRAINT fk_classes_hall FOREIGN KEY (hall_id) REFERENCES halls(id) ON DELETE RESTRICT
);

CREATE TABLE if not exists attendance (
                            id BIGSERIAL PRIMARY KEY,
                            class_id BIGINT NOT NULL,
                            student_id BIGINT NOT NULL,
                            is_present BOOLEAN NOT NULL DEFAULT TRUE,
                            comment VARCHAR(255),
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT unq_class_student UNIQUE (class_id, student_id),
                            CONSTRAINT fk_attendance_class FOREIGN KEY (class_id) REFERENCES classes(id) ON DELETE CASCADE,
                            CONSTRAINT fk_attendance_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

CREATE TABLE if not exists charges (
                         id BIGSERIAL PRIMARY KEY,
                         student_id BIGINT NOT NULL,
                         subscription_plan_id BIGINT NOT NULL,
                         amount NUMERIC(10, 2) NOT NULL,
                         is_paid BOOLEAN NOT NULL DEFAULT FALSE,
                         created_by BIGINT,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         paid_by BIGINT,
                         group_id BIGINT,
                         period DATE NOT NULL,
                         paid_at TIMESTAMP,
                         CONSTRAINT fk_charges_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE RESTRICT,
                         CONSTRAINT fk_charges_item FOREIGN KEY (subscription_plan_id) REFERENCES subscription_plans(id) ON DELETE RESTRICT,
                         CONSTRAINT fk_charges_admin FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT,
                         CONSTRAINT fk_charges_user FOREIGN KEY (paid_by) REFERENCES users(id) ON DELETE RESTRICT,
                         CONSTRAINT fk_charges_group FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE RESTRICT
);

CREATE TABLE if not exists payments (
                          id BIGSERIAL PRIMARY KEY,
                          student_id BIGINT NOT NULL,
                          amount NUMERIC(10, 2) NOT NULL,
                          payment_date DATE NOT NULL DEFAULT CURRENT_DATE,
                          received_by BIGINT NOT NULL,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          CONSTRAINT fk_payments_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE RESTRICT,
                          CONSTRAINT fk_payments_admin FOREIGN KEY (received_by) REFERENCES users(id) ON DELETE RESTRICT
);

CREATE TABLE if not exists payment_charges (
                                 payment_id BIGINT NOT NULL,
                                 charge_id BIGINT NOT NULL,
                                 PRIMARY KEY (payment_id, charge_id),
                                 CONSTRAINT fk_pc_payment FOREIGN KEY (payment_id) REFERENCES payments(id) ON DELETE CASCADE,
                                 CONSTRAINT fk_pc_charge FOREIGN KEY (charge_id) REFERENCES charges(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS group_subscriptions (
                        group_id BIGINT NOT NULL REFERENCES groups(id) ON DELETE CASCADE,
                        subscription_plan_id BIGINT NOT NULL REFERENCES subscription_plans(id) ON DELETE CASCADE,
                        PRIMARY KEY (group_id, subscription_plan_id)
);


CREATE TABLE IF NOT EXISTS charges (
                        id BIGSERIAL PRIMARY KEY,
                        student_id BIGINT NOT NULL REFERENCES students(id),
                        subscription_plan_id BIGINT NOT NULL REFERENCES subscription_plans(id),
                        group_id BIGINT REFERENCES groups(id),
                        amount NUMERIC(10, 2) NOT NULL,
                        period DATE NOT NULL,
                        is_paid BOOLEAN NOT NULL DEFAULT FALSE,
                        created_by BIGINT REFERENCES users(id),
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        paid_by BIGINT REFERENCES users(id),
                        paid_at TIMESTAMP
);
