-- 网络商城 mall_db 初始化脚本
-- 环境：MySQL 8.0 / 字符集 utf8mb4

-- 注意：不删除已有库，避免误删数据；如需重置请手工执行 DROP DATABASE mall_db;
CREATE DATABASE IF NOT EXISTS mall_db
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE mall_db;

CREATE TABLE t_product (
  id INT NOT NULL AUTO_INCREMENT COMMENT '主键，商品编号',
  name VARCHAR(64) NOT NULL COMMENT '商品名称',
  price DECIMAL(10,2) NOT NULL COMMENT '单价，保留两位小数',
  description VARCHAR(255) NOT NULL DEFAULT '' COMMENT '商品描述',
  category VARCHAR(32) NOT NULL COMMENT '分类：数码/书籍/零食/饮料',
  stock INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (id),
  KEY idx_category (category)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品表';

INSERT INTO t_product (name, price, description, category, stock) VALUES
('无线蓝牙耳机', 299.00, '降噪蓝牙耳机 续航30小时 支持快充', '数码', 100),
('机械键盘', 399.00, '87键 RGB背光 青轴 全键无冲', '数码', 80),
('游戏鼠标', 199.00, '16000DPI 电竞鼠标 可编程按键', '数码', 120),
('4K显示器', 1599.00, '27英寸 IPS面板 4K分辨率 广色域', '数码', 50),
('智能手表', 899.00, '心率监测 血氧检测 多种运动模式', '数码', 60),
('移动电源', 129.00, '20000mAh 22.5W快充 双向快充', '数码', 200),
('《Java核心技术》', 99.00, 'Java经典入门书籍 卷I 基础知识', '书籍', 150),
('《三体》全集', 68.00, '刘慈欣科幻小说 三册全集', '书籍', 200),
('《活着》', 35.00, '余华长篇小说 经典文学', '书籍', 180),
('薯片', 8.50, '原味薯片 大包装 香脆可口', '零食', 500),
('巧克力', 25.90, '牛奶巧克力 100g 丝滑口感', '零食', 300),
('辣条', 5.00, '经典辣条 5连包 麻辣鲜香', '零食', 800),
('可乐', 3.50, '330ml 罐装可乐 冰镇更佳', '饮料', 1000),
('雪碧', 3.50, '330ml 罐装雪碧 清爽柠檬味', '饮料', 1000),
('橙汁', 6.00, '100%鲜榨橙汁 500ml 无添加', '饮料', 400);

SELECT COUNT(*) AS product_count FROM t_product;
