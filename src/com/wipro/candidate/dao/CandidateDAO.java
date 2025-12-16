package com.wipro.candidate.dao;

import com.wipro.candidate.bean.CandidateBean;
import com.wipro.candidate.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;

public class CandidateDAO {
    
    // Create table if not exists
    private void createTableIfNotExists() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = DBUtil.getDBConn();
            if (conn == null) return;
            
            stmt = conn.createStatement();
            String sql = "CREATE TABLE IF NOT EXISTS CANDIDATE_TBL (" +
                        "ID VARCHAR(6) PRIMARY KEY, " +
                        "NAME VARCHAR(15), " +
                        "M1 INT(3), " +
                        "M2 INT(3), " +
                        "M3 INT(3), " +
                        "RESULT VARCHAR(15), " +
                        "GRADE VARCHAR(15)" +
                        ")";
            stmt.executeUpdate(sql);
            System.out.println("Table created/verified successfully!");
            
        } catch (SQLException e) {
            System.out.println("Error creating table: " + e.getMessage());
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {}
        }
    }
    
    public String addCandidate(CandidateBean candidateBean) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            createTableIfNotExists();
            conn = DBUtil.getDBConn();
            if (conn == null) {
                return "FAIL";
            }
            
            String sql = "INSERT INTO CANDIDATE_TBL (ID, NAME, M1, M2, M3, RESULT, GRADE) VALUES (?, ?, ?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            
            pstmt.setString(1, candidateBean.getId());
            pstmt.setString(2, candidateBean.getName());
            pstmt.setInt(3, candidateBean.getM1());
            pstmt.setInt(4, candidateBean.getM2());
            pstmt.setInt(5, candidateBean.getM3());
            pstmt.setString(6, candidateBean.getResult());
            pstmt.setString(7, candidateBean.getGrade());
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                return "SUCCESS";
            } else {
                return "FAIL";
            }
        } catch (SQLException e) {
            System.out.println("Database error in addCandidate: " + e.getMessage());
            return "FAIL";
        } finally {
            try {
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {}
        }
    }
    
    public ArrayList<CandidateBean> getByResult(String criteria) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        ArrayList<CandidateBean> candidateList = new ArrayList<>();
        
        try {
            conn = DBUtil.getDBConn();
            if (conn == null) {
                return null;
            }
            
            String sql;
            if (criteria.equalsIgnoreCase("PASS")) {
                sql = "SELECT * FROM CANDIDATE_TBL WHERE RESULT = 'PASS'";
            } else if (criteria.equalsIgnoreCase("FAIL")) {
                sql = "SELECT * FROM CANDIDATE_TBL WHERE RESULT = 'FAIL'";
            } else if (criteria.equalsIgnoreCase("ALL")) {
                sql = "SELECT * FROM CANDIDATE_TBL";
            } else {
                return null;
            }
            
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            
            boolean hasRecords = false;
            while (rs.next()) {
                hasRecords = true;
                CandidateBean candidate = new CandidateBean();
                candidate.setId(rs.getString("ID"));
                candidate.setName(rs.getString("NAME"));
                candidate.setM1(rs.getInt("M1"));
                candidate.setM2(rs.getInt("M2"));
                candidate.setM3(rs.getInt("M3"));
                candidate.setResult(rs.getString("RESULT"));
                candidate.setGrade(rs.getString("GRADE"));
                candidateList.add(candidate);
            }
            
            if (!hasRecords) {
                return null;
            }
            
            return candidateList;
            
        } catch (SQLException e) {
            System.out.println("Database error in getByResult: " + e.getMessage());
            return null;
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {}
        }
    }
    
    public String generateCandidateId(String name) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBUtil.getDBConn();
            if (conn == null) {
                // Fallback: generate ID without database
                return generateFallbackId(name);
            }
            
            // Get first 2 letters in uppercase
            String prefix = name.substring(0, 2).toUpperCase();
            
            // Get next sequence number from database
            // Check if we have a sequence table or use max ID
            String checkSeqSQL = "SELECT MAX(ID) as max_id FROM CANDIDATE_TBL WHERE ID LIKE ?";
            pstmt = conn.prepareStatement(checkSeqSQL);
            pstmt.setString(1, prefix + "%");
            rs = pstmt.executeQuery();
            
            int nextNumber = 5000; // Start from 5000
            
            if (rs.next()) {
                String maxId = rs.getString("max_id");
                if (maxId != null && maxId.startsWith(prefix)) {
                    try {
                        String numStr = maxId.substring(2);
                        int currentNum = Integer.parseInt(numStr);
                        nextNumber = currentNum + 1;
                        
                        // Ensure within range 5000-7000
                        if (nextNumber > 7000) {
                            nextNumber = 5000;
                        }
                    } catch (NumberFormatException e) {
                        nextNumber = 5000;
                    }
                }
            }
            
            // Close previous resources
            rs.close();
            pstmt.close();
            
            // Create sequence simulation table if not exists
            String createSeqTable = "CREATE TABLE IF NOT EXISTS CANDID_SEQ (" +
                                   "prefix VARCHAR(2) PRIMARY KEY, " +
                                   "next_value INT)";
            Statement stmt = conn.createStatement();
            stmt.executeUpdate(createSeqTable);
            
            // Insert or update sequence
            String updateSeqSQL = "INSERT INTO CANDID_SEQ (prefix, next_value) VALUES (?, ?) " +
                                 "ON DUPLICATE KEY UPDATE next_value = ?";
            pstmt = conn.prepareStatement(updateSeqSQL);
            pstmt.setString(1, prefix);
            pstmt.setInt(2, nextNumber + 1);
            pstmt.setInt(3, nextNumber + 1);
            pstmt.executeUpdate();
            
            return prefix + nextNumber;
            
        } catch (Exception e) {
            System.out.println("Error generating candidate ID: " + e.getMessage());
            // Fallback ID generation
            return generateFallbackId(name);
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {}
        }
    }
    
    private String generateFallbackId(String name) {
        if (name == null || name.length() < 2) {
            return null;
        }
        String prefix = name.substring(0, 2).toUpperCase();
        // Generate a number between 5000 and 7000 based on name hash
        int hash = Math.abs(name.hashCode());
        int number = 5000 + (hash % 2001); // 5000 to 7000
        return prefix + number;
    }
}