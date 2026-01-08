-- 表3-1 学生表（student）
CREATE TABLE student (
                         username CHAR(12) PRIMARY KEY,
                         name VARCHAR(10) NOT NULL,
                         gender ENUM('男', '女'),
                         age TINYINT,
                         admission_year CHAR(4),
                         college VARCHAR(15),
                         phone_num CHAR(11),
                         password VARCHAR(20) NOT NULL CHECK (LENGTH(password) BETWEEN 6 AND 20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 表3-2 宿舍管理员表（dorm_manager）
CREATE TABLE dorm_manager (
                              username VARCHAR(10) PRIMARY KEY,
                              name VARCHAR(10) NOT NULL,
                              gender ENUM('男', '女'),
                              age TINYINT,
                              phone_num CHAR(11),
                              dormbuild_id CHAR(2),
                              password VARCHAR(20) NOT NULL CHECK (LENGTH(password) BETWEEN 6 AND 20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍管理员表';

-- 表3-3 系统管理员表（admin）
CREATE TABLE admin (
                       username VARCHAR(10) PRIMARY KEY,
                       name VARCHAR(10) NOT NULL,
                       gender ENUM('男', '女'),
                       age TINYINT,
                       phone_num CHAR(11),
                       password VARCHAR(20) NOT NULL CHECK (LENGTH(password) BETWEEN 6 AND 20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统管理员表';

-- 表3-4 楼栋表（dorm_build）
CREATE TABLE dorm_build (
                            dormbuild_id VARCHAR(2) PRIMARY KEY,
                            dormbuild_name VARCHAR(20) NOT NULL,
                            dormbuild_detail ENUM('男生宿舍', '女生宿舍') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='楼栋表';

-- 表3-5 宿舍表（dorm_room）
CREATE TABLE dorm_room (
                           dormbuild_id VARCHAR(2),
                           dormroom_id VARCHAR(5),
                           floor_num CHAR(1),
                           max_capacity CHAR(1),
                           current_capacity TINYINT,
                           first_bed CHAR(12),
                           second_bed CHAR(12),
                           third_bed CHAR(12),
                           fourth_bed CHAR(12),
                           PRIMARY KEY (dormbuild_id, dormroom_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍表';

-- 表3-6 调宿记录表（adjust_room）
CREATE TABLE adjust_room (
                             id INT PRIMARY KEY AUTO_INCREMENT,
                             username CHAR(12) NOT NULL,
                             name VARCHAR(10),
                             towardsroom_id VARCHAR(5),
                             towardsbed_id CHAR(1),
                             currentroom_id VARCHAR(5),
                             currentbed_id CHAR(1),
                             state ENUM('未处理', '通过', '驳回'),
                             apply_time DATETIME,
                             finish_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 AUTO_INCREMENT=1 COMMENT='调宿记录表';

-- 表3-7 报修记录表（repair）
CREATE TABLE repair (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        repairer VARCHAR(10),
                        dormbuild_id VARCHAR(2) NOT NULL,
                        dormroom_id VARCHAR(5),
                        title VARCHAR(20),
                        content TEXT,
                        state ENUM('未处理', '已完成', '处理中'),
                        order_buildtime DATETIME,
                        order_finishtime DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 AUTO_INCREMENT=1 COMMENT='报修记录表';

-- 表3-8 通知表（notice）
CREATE TABLE notice (
                        id INT PRIMARY KEY AUTO_INCREMENT,
                        title VARCHAR(20),
                        content TEXT NOT NULL,
                        author VARCHAR(10),
                        release_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 AUTO_INCREMENT=1 COMMENT='通知表';

-- 表3-9 访客表（visitor）
CREATE TABLE visitor (
                         id INT PRIMARY KEY AUTO_INCREMENT,
                         name VARCHAR(10) NOT NULL,
                         gender ENUM('男', '女'),
                         phone_num CHAR(11),
                         origin_city VARCHAR(10),
                         dormbuild_id VARCHAR(2),
                         content TEXT,
                         visit_time DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 AUTO_INCREMENT=1 COMMENT='访客表';