package com.mall.dao;

import com.mall.entity.Product;
import com.mall.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品 DAO：使用 JDBC + PreparedStatement 访问 MySQL 8 的 t_product 表。
 * 只做 SQL 与结果集映射，不含任何业务判断。
 */
public class ProductDao {

    /** 列表查询：按编号倒序，最新商品排在最前。 */
    public List<Product> findAll() {
        String sql = "SELECT id, name, price, description, category, stock FROM t_product ORDER BY id DESC";
        List<Product> list = new ArrayList<Product>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("查询商品列表失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 按主键查询单个商品，查不到返回 null。 */
    public Product findById(int id) {
        String sql = "SELECT id, name, price, description, category, stock FROM t_product WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("查询商品失败，id=" + id, e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 新增商品，返回自增主键；失败返回 0。 */
    public int insert(Product product) {
        String sql = "INSERT INTO t_product (name, price, description, category, stock) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setString(1, product.getName());
            ps.setDouble(2, product.getPrice());
            ps.setString(3, product.getDescription());
            ps.setString(4, product.getCategory());
            ps.setInt(5, product.getStock());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("新增商品失败", e);
        } finally {
            DBUtil.close(rs, ps, conn);
        }
    }

    /** 扣减库存，库存不足时 affected 行数为 0。 */
    public int decreaseStock(int id, int quantity) {
        String sql = "UPDATE t_product SET stock = stock - ? WHERE id = ? AND stock >= ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, quantity);
            ps.setInt(2, id);
            ps.setInt(3, quantity);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("扣减库存失败，id=" + id, e);
        } finally {
            DBUtil.close(null, ps, conn);
        }
    }

    /** 按主键删除，用于实验中的 CRUD 验证。 */
    public int deleteById(int id) {
        String sql = "DELETE FROM t_product WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除商品失败，id=" + id, e);
        } finally {
            DBUtil.close(null, ps, conn);
        }
    }

    /** 结果集到实体的字段映射，集中一处便于维护。 */
    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getDouble("price"));
        p.setDescription(rs.getString("description"));
        p.setCategory(rs.getString("category"));
        p.setStock(rs.getInt("stock"));
        return p;
    }
}
