DROP DATABASE IF EXISTS `auth_service`;

CREATE DATABASE `auth_service` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

USE `auth_service`;

DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`
(
    `id`     bigint      NOT NULL COMMENT '部门ID',
    `create_time`        varchar(50)      COMMENT '创建时间',
    `sort_order`  int         NOT NULL DEFAULT '0' COMMENT '排序',
    `create_by`   varchar(64) NOT NULL DEFAULT ' ' COMMENT '创建人',
    `update_by`   varchar(64) NOT NULL DEFAULT ' ' COMMENT '修改人',
    `update_time` datetime             DEFAULT NULL COMMENT '修改时间',
    `del_flag`    char(1)              DEFAULT '0' COMMENT '删除标志',
    `parent_id`   bigint               DEFAULT NULL COMMENT '父级部门ID',
    PRIMARY KEY (`dept_id`) USING BTREE
) ENGINE = InnoDB COMMENT ='部门管理';