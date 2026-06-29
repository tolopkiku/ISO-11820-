package com.iso11820.data;

import com.iso11820.models.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * SQLite 数据库操作封装
 */
public class DbHelper {
    private final String connUrl;

    public DbHelper(String dbPath) {
        this.connUrl = "jdbc:sqlite:" + dbPath;
        initializeDatabase();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(connUrl);
    }

    private void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            // 创建表结构
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS operators (
                    userid   TEXT NOT NULL,
                    username TEXT NOT NULL,
                    pwd      TEXT NOT NULL,
                    usertype TEXT NOT NULL
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS apparatus (
                    apparatusid   INTEGER NOT NULL PRIMARY KEY,
                    innernumber   TEXT NOT NULL,
                    apparatusname TEXT NOT NULL,
                    checkdatef    TEXT NOT NULL,
                    checkdatet    TEXT NOT NULL,
                    pidport       TEXT NOT NULL,
                    powerport     TEXT NOT NULL,
                    constpower    INTEGER
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS productmaster (
                    productid   TEXT NOT NULL PRIMARY KEY,
                    productname TEXT NOT NULL,
                    specific    TEXT NOT NULL,
                    diameter    REAL NOT NULL,
                    height      REAL NOT NULL,
                    flag        TEXT
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS testmaster (
                    productid        TEXT NOT NULL,
                    testid           TEXT NOT NULL,
                    testdate         TEXT NOT NULL,
                    ambtemp          REAL NOT NULL,
                    ambhumi          REAL NOT NULL,
                    according        TEXT NOT NULL,
                    operator         TEXT NOT NULL,
                    apparatusid      TEXT NOT NULL,
                    apparatusname    TEXT NOT NULL,
                    apparatuschkdate TEXT NOT NULL,
                    rptno            TEXT NOT NULL,
                    preweight        REAL NOT NULL,
                    postweight       REAL NOT NULL,
                    lostweight       REAL NOT NULL,
                    lostweight_per   REAL NOT NULL,
                    totaltesttime    INTEGER NOT NULL,
                    constpower       INTEGER NOT NULL,
                    phenocode        TEXT NOT NULL,
                    flametime        INTEGER NOT NULL,
                    flameduration    INTEGER NOT NULL,
                    maxtf1           REAL NOT NULL,
                    maxtf2           REAL NOT NULL,
                    maxts            REAL NOT NULL,
                    maxtc            REAL NOT NULL,
                    maxtf1_time      INTEGER NOT NULL,
                    maxtf2_time      INTEGER NOT NULL,
                    maxts_time       INTEGER NOT NULL,
                    maxtc_time       INTEGER NOT NULL,
                    finaltf1         REAL NOT NULL,
                    finaltf2         REAL NOT NULL,
                    finalts          REAL NOT NULL,
                    finaltc          REAL NOT NULL,
                    finaltf1_time    INTEGER NOT NULL,
                    finaltf2_time    INTEGER NOT NULL,
                    finalts_time     INTEGER NOT NULL,
                    finaltc_time     INTEGER NOT NULL,
                    deltatf1         REAL NOT NULL,
                    deltatf2         REAL NOT NULL,
                    deltatf          REAL NOT NULL,
                    deltats          REAL NOT NULL,
                    deltatc          REAL NOT NULL,
                    memo             TEXT,
                    flag             TEXT,
                    PRIMARY KEY (productid, testid),
                    FOREIGN KEY (productid) REFERENCES productmaster(productid)
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS sensors (
                    sensorid    INTEGER NOT NULL PRIMARY KEY,
                    sensorname  TEXT NOT NULL,
                    dispname    TEXT NOT NULL,
                    sensorgroup TEXT NOT NULL,
                    unit        TEXT NOT NULL,
                    discription TEXT NOT NULL,
                    flag        TEXT NOT NULL,
                    signalzero  REAL NOT NULL,
                    signalspan  REAL NOT NULL,
                    outputzero  REAL NOT NULL,
                    outputspan  REAL NOT NULL,
                    outputvalue REAL NOT NULL,
                    inputvalue  REAL NOT NULL,
                    signaltype  INTEGER NOT NULL
                )
            """);
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS CalibrationRecords (
                    Id                 TEXT NOT NULL PRIMARY KEY,
                    CalibrationDate    TEXT NOT NULL,
                    CalibrationType    TEXT NOT NULL,
                    ApparatusId        INTEGER NOT NULL,
                    Operator           TEXT NOT NULL,
                    TemperatureData    TEXT NOT NULL,
                    UniformityResult   REAL,
                    MaxDeviation       REAL,
                    AverageTemperature REAL,
                    PassedCriteria     INTEGER NOT NULL,
                    Remarks            TEXT NOT NULL,
                    CreatedAt          TEXT NOT NULL,
                    TempA1 REAL, TempA2 REAL, TempA3 REAL,
                    TempB1 REAL, TempB2 REAL, TempB3 REAL,
                    TempC1 REAL, TempC2 REAL, TempC3 REAL,
                    TAvg        REAL,
                    TAvgAxis1   REAL, TAvgAxis2 REAL, TAvgAxis3 REAL,
                    TAvgLevela  REAL, TAvgLevelb REAL, TAvgLevelc REAL,
                    TDevAxis1   REAL, TDevAxis2 REAL, TDevAxis3 REAL,
                    TDevLevela  REAL, TDevLevelb REAL, TDevLevelc REAL,
                    TAvgDevAxis REAL, TAvgDevLevel REAL,
                    CenterTempData TEXT,
                    Memo           TEXT
                )
            """);

            // 创建索引
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS IX_Testmaster_Testdate ON testmaster (testdate)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS IX_Testmaster_Operator ON testmaster (operator)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS IX_Testmaster_Testdate_Productid ON testmaster (testdate, productid)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS IX_CalibrationRecord_Date ON CalibrationRecords (CalibrationDate)");
            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS IX_CalibrationRecord_Operator ON CalibrationRecords (Operator)");

            // 插入初始数据
            String today = LocalDate.now().toString();
            String nextYear = LocalDate.now().plusYears(1).toString();

            stmt.executeUpdate("""
                INSERT OR IGNORE INTO operators (userid, username, pwd, usertype)
                SELECT '1', 'admin', '123456', 'admin'
                WHERE NOT EXISTS (SELECT 1 FROM operators WHERE username = 'admin')
            """);
            stmt.executeUpdate("""
                INSERT OR IGNORE INTO operators (userid, username, pwd, usertype)
                SELECT '2', 'experimenter', '123456', 'operator'
                WHERE NOT EXISTS (SELECT 1 FROM operators WHERE username = 'experimenter')
            """);
            stmt.executeUpdate(String.format("""
                INSERT OR IGNORE INTO apparatus (apparatusid, innernumber, apparatusname, checkdatef, checkdatet, pidport, powerport, constpower)
                SELECT 0, 'FURNACE-01', '一号试验炉', '%s', '%s', 'COM9', 'COM9', 2048
                WHERE NOT EXISTS (SELECT 1 FROM apparatus WHERE apparatusid = 0)
            """, today, nextYear));

            // 插入传感器
            int[][] sensorData = {
                {0, 0, 0, 0, 1000, 0, 0, 4},
                {1, 0, 0, 0, 1000, 0, 0, 4},
                {2, 0, 0, 0, 1000, 0, 0, 4},
                {3, 0, 0, 0, 1000, 0, 0, 4},
                {16, 0, 0, 0, 1000, 0, 0, 4}
            };
            String[][] sensorNames = {
                {"0", "Sensor0", "炉温1", "采集", "℃", "炉温1", "启用"},
                {"1", "Sensor1", "炉温2", "采集", "℃", "炉温2", "启用"},
                {"2", "Sensor2", "表面温度", "采集", "℃", "表面温度", "启用"},
                {"3", "Sensor3", "中心温度", "采集", "℃", "中心温度", "启用"},
                {"16", "Sensor16", "校准温度", "校准", "℃", "校准温度", "启用"}
            };

            for (int i = 0; i < sensorNames.length; i++) {
                String[] sn = sensorNames[i];
                int[] sd = sensorData[i];
                stmt.executeUpdate(String.format("""
                    INSERT OR IGNORE INTO sensors (sensorid, sensorname, dispname, sensorgroup, unit, discription, flag, signalzero, signalspan, outputzero, outputspan, outputvalue, inputvalue, signaltype)
                    SELECT %s, '%s', '%s', '%s', '%s', '%s', '%s', %d, %d, %d, %d, %d, %d, %d
                    WHERE NOT EXISTS (SELECT 1 FROM sensors WHERE sensorid = %s)
                """, sn[0], sn[1], sn[2], sn[3], sn[4], sn[5], sn[6], sd[0], sd[1], sd[2], sd[3], sd[4], sd[5], sd[6], sn[0]));
            }

        } catch (SQLException e) {
            throw new RuntimeException("数据库初始化失败", e);
        }
    }

    // ===== 登录验证 =====
    public LoginResult login(String username, String pwd) {
        String sql = "SELECT userid, usertype FROM operators WHERE username=? AND pwd=?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, pwd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new LoginResult(true, rs.getString(1), rs.getString(2));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new LoginResult(false, "", "");
    }

    public record LoginResult(boolean success, String userId, String userType) {}

    // ===== 设备信息 =====
    public Apparatus getApparatus() {
        String sql = "SELECT * FROM apparatus LIMIT 1";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                Apparatus a = new Apparatus();
                a.setApparatusId(rs.getInt("apparatusid"));
                a.setInnerNumber(rs.getString("innernumber"));
                a.setApparatusName(rs.getString("apparatusname"));
                a.setCheckDateF(LocalDate.parse(rs.getString("checkdatef")));
                a.setCheckDateT(LocalDate.parse(rs.getString("checkdatet")));
                a.setPidPort(rs.getString("pidport"));
                a.setPowerPort(rs.getString("powerport"));
                a.setConstPower(rs.getObject("constpower") != null ? rs.getInt("constpower") : null);
                return a;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===== 样品操作 =====
    public void upsertProduct(String productId, String productName, String specific, double diameter, double height) {
        String sql = """
            INSERT INTO productmaster (productid, productname, specific, diameter, height, flag)
            VALUES (?, ?, ?, ?, ?, NULL)
            ON CONFLICT(productid) DO UPDATE SET
                productname = excluded.productname,
                specific = excluded.specific,
                diameter = excluded.diameter,
                height = excluded.height
        """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            ps.setString(2, productName);
            ps.setString(3, specific);
            ps.setDouble(4, diameter);
            ps.setDouble(5, height);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== 新建试验 =====
    public void insertTest(String productId, String testId, String operatorName,
                           double preweight, double ambtemp, double ambhumi) {
        String today = LocalDate.now().toString();
        String sql = """
            INSERT INTO testmaster
                (productid, testid, testdate, operator, ambtemp, ambhumi,
                 according, apparatusid, apparatusname, apparatuschkdate, rptno,
                 preweight, postweight, lostweight, lostweight_per,
                 totaltesttime, constpower, phenocode, flametime, flameduration,
                 maxtf1,maxtf2,maxts,maxtc,
                 maxtf1_time,maxtf2_time,maxts_time,maxtc_time,
                 finaltf1,finaltf2,finalts,finaltc,
                 finaltf1_time,finaltf2_time,finalts_time,finaltc_time,
                 deltatf1,deltatf2,deltatf,deltats,deltatc)
            VALUES (?,?,?,?,?,?, 'ISO 11820:2022','FURNACE-01','一号试验炉',?,?,
                    ?,0,0,0, 0,0,'',0,0,
                    0,0,0,0,0,0,0,0,
                    0,0,0,0,0,0,0,0,
                    0,0,0,0,0)
        """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            ps.setString(2, testId);
            ps.setString(3, today);
            ps.setString(4, operatorName);
            ps.setDouble(5, ambtemp);
            ps.setDouble(6, ambhumi);
            ps.setString(7, today);
            ps.setString(8, productId);
            ps.setDouble(9, preweight);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== 更新试验结果 =====
    public void updateTestResult(TestMaster test) {
        String sql = """
            UPDATE testmaster SET
                postweight=?, lostweight=?, lostweight_per=?,
                deltatf=?, totaltesttime=?, phenocode=?,
                flametime=?, flameduration=?,
                maxtf1=?, maxtf2=?, maxts=?, maxtc=?,
                maxtf1_time=?, maxtf2_time=?, maxts_time=?, maxtc_time=?,
                finaltf1=?, finaltf2=?, finalts=?, finaltc=?,
                finaltf1_time=?, finaltf2_time=?, finalts_time=?, finaltc_time=?,
                deltatf1=?, deltatf2=?, deltats=?, deltatc=?,
                memo=?, flag='10000000'
            WHERE productid=? AND testid=?
        """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, test.getPostWeight());
            ps.setDouble(2, test.getLostWeight());
            ps.setDouble(3, test.getLostWeightPer());
            ps.setDouble(4, test.getDeltaTf());
            ps.setInt(5, test.getTotalTestTime());
            ps.setString(6, test.getPhenoCode());
            ps.setInt(7, test.getFlameTime());
            ps.setInt(8, test.getFlameDuration());
            ps.setDouble(9, test.getMaxTf1());
            ps.setDouble(10, test.getMaxTf2());
            ps.setDouble(11, test.getMaxTs());
            ps.setDouble(12, test.getMaxTc());
            ps.setInt(13, test.getMaxTf1Time());
            ps.setInt(14, test.getMaxTf2Time());
            ps.setInt(15, test.getMaxTsTime());
            ps.setInt(16, test.getMaxTcTime());
            ps.setDouble(17, test.getFinalTf1());
            ps.setDouble(18, test.getFinalTf2());
            ps.setDouble(19, test.getFinalTs());
            ps.setDouble(20, test.getFinalTc());
            ps.setInt(21, test.getFinalTf1Time());
            ps.setInt(22, test.getFinalTf2Time());
            ps.setInt(23, test.getFinalTsTime());
            ps.setInt(24, test.getFinalTcTime());
            ps.setDouble(25, test.getDeltaTf1());
            ps.setDouble(26, test.getDeltaTf2());
            ps.setDouble(27, test.getDeltaTs());
            ps.setDouble(28, test.getDeltaTc());
            ps.setString(29, test.getMemo());
            ps.setString(30, test.getProductId());
            ps.setString(31, test.getTestId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ===== 查询试验历史 =====
    public List<TestMaster> queryTests(LocalDate from, LocalDate to, String productId, String operatorName) {
        List<TestMaster> result = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM testmaster WHERE testdate BETWEEN ? AND ?");
        List<Object> params = new ArrayList<>();
        params.add(from.toString());
        params.add(to.toString());

        if (productId != null && !productId.isEmpty()) {
            sql.append(" AND productid LIKE ?");
            params.add("%" + productId + "%");
        }
        if (operatorName != null && !operatorName.isEmpty()) {
            sql.append(" AND operator = ?");
            params.add(operatorName);
        }
        sql.append(" ORDER BY testdate DESC, testid DESC");

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(readTestMaster(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    public TestMaster getTest(String productId, String testId) {
        String sql = "SELECT * FROM testmaster WHERE productid=? AND testid=?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            ps.setString(2, testId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return readTestMaster(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public TestMaster getActiveTest() {
        String sql = "SELECT * FROM testmaster WHERE flag IS NULL OR flag != '10000000' ORDER BY testdate DESC LIMIT 1";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return readTestMaster(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===== 校准记录 =====
    public void insertCalibration(CalibrationRecord record) {
        String sql = """
            INSERT INTO CalibrationRecords
                (Id, CalibrationDate, CalibrationType, ApparatusId, Operator, TemperatureData,
                 UniformityResult, MaxDeviation, AverageTemperature, PassedCriteria, Remarks, CreatedAt,
                 TempA1,TempA2,TempA3,TempB1,TempB2,TempB3,TempC1,TempC2,TempC3,
                 TAvg,TAvgAxis1,TAvgAxis2,TAvgAxis3,TAvgLevela,TAvgLevelb,TAvgLevelc,
                 TDevAxis1,TDevAxis2,TDevAxis3,TDevLevela,TDevLevelb,TDevLevelc,
                 TAvgDevAxis,TAvgDevLevel,CenterTempData,Memo)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, record.getId());
            ps.setString(2, record.getCalibrationDate());
            ps.setString(3, record.getCalibrationType());
            ps.setInt(4, record.getApparatusId());
            ps.setString(5, record.getOperatorName());
            ps.setString(6, record.getTemperatureData());
            setNullableDouble(ps, 7, record.getUniformityResult());
            setNullableDouble(ps, 8, record.getMaxDeviation());
            setNullableDouble(ps, 9, record.getAverageTemperature());
            ps.setInt(10, record.getPassedCriteria());
            ps.setString(11, record.getRemarks());
            ps.setString(12, record.getCreatedAt());
            setNullableDouble(ps, 13, record.getTempA1());
            setNullableDouble(ps, 14, record.getTempA2());
            setNullableDouble(ps, 15, record.getTempA3());
            setNullableDouble(ps, 16, record.getTempB1());
            setNullableDouble(ps, 17, record.getTempB2());
            setNullableDouble(ps, 18, record.getTempB3());
            setNullableDouble(ps, 19, record.getTempC1());
            setNullableDouble(ps, 20, record.getTempC2());
            setNullableDouble(ps, 21, record.getTempC3());
            setNullableDouble(ps, 22, record.getTAvg());
            setNullableDouble(ps, 23, record.getTAvgAxis1());
            setNullableDouble(ps, 24, record.getTAvgAxis2());
            setNullableDouble(ps, 25, record.getTAvgAxis3());
            setNullableDouble(ps, 26, record.getTAvgLevela());
            setNullableDouble(ps, 27, record.getTAvgLevelb());
            setNullableDouble(ps, 28, record.getTAvgLevelc());
            setNullableDouble(ps, 29, record.getTDevAxis1());
            setNullableDouble(ps, 30, record.getTDevAxis2());
            setNullableDouble(ps, 31, record.getTDevAxis3());
            setNullableDouble(ps, 32, record.getTDevLevela());
            setNullableDouble(ps, 33, record.getTDevLevelb());
            setNullableDouble(ps, 34, record.getTDevLevelc());
            setNullableDouble(ps, 35, record.getTAvgDevAxis());
            setNullableDouble(ps, 36, record.getTAvgDevLevel());
            ps.setString(37, record.getCenterTempData());
            ps.setString(38, record.getMemo());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<CalibrationRecord> getCalibrationHistory() {
        List<CalibrationRecord> result = new ArrayList<>();
        String sql = "SELECT * FROM CalibrationRecords ORDER BY CalibrationDate DESC";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.add(readCalibration(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ===== 操作员列表 =====
    public List<String> getOperators() {
        List<String> result = new ArrayList<>();
        String sql = "SELECT username FROM operators";
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(rs.getString(1));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return result;
    }

    // ===== 辅助方法 =====
    private TestMaster readTestMaster(ResultSet rs) throws SQLException {
        TestMaster t = new TestMaster();
        t.setProductId(rs.getString("productid"));
        t.setTestId(rs.getString("testid"));
        t.setTestDate(LocalDate.parse(rs.getString("testdate")));
        t.setAmbTemp(rs.getDouble("ambtemp"));
        t.setAmbHumi(rs.getDouble("ambhumi"));
        t.setAccording(rs.getString("according"));
        t.setOperatorName(rs.getString("operator"));
        t.setApparatusId(rs.getString("apparatusid"));
        t.setApparatusName(rs.getString("apparatusname"));
        t.setApparatusChkDate(LocalDate.parse(rs.getString("apparatuschkdate")));
        t.setRptNo(rs.getString("rptno"));
        t.setPreWeight(rs.getDouble("preweight"));
        t.setPostWeight(rs.getDouble("postweight"));
        t.setLostWeight(rs.getDouble("lostweight"));
        t.setLostWeightPer(rs.getDouble("lostweight_per"));
        t.setTotalTestTime(rs.getInt("totaltesttime"));
        t.setConstPower(rs.getInt("constpower"));
        t.setPhenoCode(rs.getString("phenocode"));
        t.setFlameTime(rs.getInt("flametime"));
        t.setFlameDuration(rs.getInt("flameduration"));
        t.setMaxTf1(rs.getDouble("maxtf1"));
        t.setMaxTf2(rs.getDouble("maxtf2"));
        t.setMaxTs(rs.getDouble("maxts"));
        t.setMaxTc(rs.getDouble("maxtc"));
        t.setMaxTf1Time(rs.getInt("maxtf1_time"));
        t.setMaxTf2Time(rs.getInt("maxtf2_time"));
        t.setMaxTsTime(rs.getInt("maxts_time"));
        t.setMaxTcTime(rs.getInt("maxtc_time"));
        t.setFinalTf1(rs.getDouble("finaltf1"));
        t.setFinalTf2(rs.getDouble("finaltf2"));
        t.setFinalTs(rs.getDouble("finalts"));
        t.setFinalTc(rs.getDouble("finaltc"));
        t.setFinalTf1Time(rs.getInt("finaltf1_time"));
        t.setFinalTf2Time(rs.getInt("finaltf2_time"));
        t.setFinalTsTime(rs.getInt("finalts_time"));
        t.setFinalTcTime(rs.getInt("finaltc_time"));
        t.setDeltaTf1(rs.getDouble("deltatf1"));
        t.setDeltaTf2(rs.getDouble("deltatf2"));
        t.setDeltaTf(rs.getDouble("deltatf"));
        t.setDeltaTs(rs.getDouble("deltats"));
        t.setDeltaTc(rs.getDouble("deltatc"));
        t.setMemo(rs.getString("memo"));
        t.setFlag(rs.getString("flag"));
        return t;
    }

    private CalibrationRecord readCalibration(ResultSet rs) throws SQLException {
        CalibrationRecord r = new CalibrationRecord();
        r.setId(rs.getString("Id"));
        r.setCalibrationDate(rs.getString("CalibrationDate"));
        r.setCalibrationType(rs.getString("CalibrationType"));
        r.setApparatusId(rs.getInt("ApparatusId"));
        r.setOperatorName(rs.getString("Operator"));
        r.setTemperatureData(rs.getString("TemperatureData"));
        r.setUniformityResult(getNullableDouble(rs, "UniformityResult"));
        r.setMaxDeviation(getNullableDouble(rs, "MaxDeviation"));
        r.setAverageTemperature(getNullableDouble(rs, "AverageTemperature"));
        r.setPassedCriteria(rs.getInt("PassedCriteria"));
        r.setRemarks(rs.getString("Remarks"));
        r.setCreatedAt(rs.getString("CreatedAt"));
        r.setTempA1(getNullableDouble(rs, "TempA1"));
        r.setTempA2(getNullableDouble(rs, "TempA2"));
        r.setTempA3(getNullableDouble(rs, "TempA3"));
        r.setTempB1(getNullableDouble(rs, "TempB1"));
        r.setTempB2(getNullableDouble(rs, "TempB2"));
        r.setTempB3(getNullableDouble(rs, "TempB3"));
        r.setTempC1(getNullableDouble(rs, "TempC1"));
        r.setTempC2(getNullableDouble(rs, "TempC2"));
        r.setTempC3(getNullableDouble(rs, "TempC3"));
        r.setTAvg(getNullableDouble(rs, "TAvg"));
        r.setTAvgAxis1(getNullableDouble(rs, "TAvgAxis1"));
        r.setTAvgAxis2(getNullableDouble(rs, "TAvgAxis2"));
        r.setTAvgAxis3(getNullableDouble(rs, "TAvgAxis3"));
        r.setTAvgLevela(getNullableDouble(rs, "TAvgLevela"));
        r.setTAvgLevelb(getNullableDouble(rs, "TAvgLevelb"));
        r.setTAvgLevelc(getNullableDouble(rs, "TAvgLevelc"));
        r.setTDevAxis1(getNullableDouble(rs, "TDevAxis1"));
        r.setTDevAxis2(getNullableDouble(rs, "TDevAxis2"));
        r.setTDevAxis3(getNullableDouble(rs, "TDevAxis3"));
        r.setTDevLevela(getNullableDouble(rs, "TDevLevela"));
        r.setTDevLevelb(getNullableDouble(rs, "TDevLevelb"));
        r.setTDevLevelc(getNullableDouble(rs, "TDevLevelc"));
        r.setTAvgDevAxis(getNullableDouble(rs, "TAvgDevAxis"));
        r.setTAvgDevLevel(getNullableDouble(rs, "TAvgDevLevel"));
        r.setCenterTempData(rs.getString("CenterTempData"));
        r.setMemo(rs.getString("Memo"));
        return r;
    }

    private Double getNullableDouble(ResultSet rs, String column) throws SQLException {
        double val = rs.getDouble(column);
        return rs.wasNull() ? null : val;
    }

    private void setNullableDouble(PreparedStatement ps, int index, Double value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.REAL);
        } else {
            ps.setDouble(index, value);
        }
    }
}