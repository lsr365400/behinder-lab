/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.dao;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.rebeyond.behinder.dao.DBClient;
import net.rebeyond.behinder.dao.PrimaryKey;
import net.rebeyond.behinder.dao.ShellManager;
import net.rebeyond.behinder.entity.AlreadyExistException;
import net.rebeyond.behinder.utils.Utils;

public class BaseDao {
    private ShellManager shellManager;
    protected Connection connection;

    public BaseDao() {
        try {
            this.connection = DBClient.getConnection();
        } catch (Exception exception) {
            exception.printStackTrace();
        }
    }

    public static void main(String[] args2) throws Exception {
    }

    private List<Field> getUniqueKey(Class clazz) {
        ArrayList<Field> list = new ArrayList<Field>();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.getDeclaredAnnotation(PrimaryKey.class) == null) continue;
            list.add(field);
        }
        return list;
    }

    public int addEntity(Object entity) throws Exception {
        Class<?> clazz = entity.getClass();
        String table = clazz.getSimpleName();
        ArrayList<Field> uniqueKeyList = new ArrayList<Field>();
        String insertSQL = String.format("insert into %s", table);
        String keySQL = "(";
        String valueSQL = " values(";
        ArrayList<Object> valueList = new ArrayList<Object>();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            if (field.getDeclaredAnnotation(PrimaryKey.class) != null) {
                uniqueKeyList.add(field);
            }
            if (field.getName().equals("id") || field.get(entity) == null) continue;
            keySQL = keySQL + field.getName() + ",";
            valueSQL = valueSQL + "?,";
            valueList.add(field.get(entity));
        }
        keySQL = keySQL.substring(0, keySQL.length() - 1) + ")";
        valueSQL = valueSQL.substring(0, valueSQL.length() - 1) + ")";
        insertSQL = insertSQL + keySQL + valueSQL;
        String findSQL = String.format("select count(*) from %s where ", table);
        String whereSQL = "";
        for (Field uniqueField : uniqueKeyList) {
            whereSQL = whereSQL + uniqueField.getName() + "=? and ";
        }
        whereSQL = whereSQL + " 1=1";
        findSQL = findSQL + whereSQL;
        PreparedStatement statement = this.connection.prepareStatement(findSQL);
        for (int i = 0; i < uniqueKeyList.size(); ++i) {
            Field field = (Field)uniqueKeyList.get(i);
            if (Integer.TYPE.equals(field.getType())) {
                statement.setInt(i + 1, field.getInt(entity));
                continue;
            }
            if (String.class.equals(field.getType())) {
                statement.setString(i + 1, field.get(entity).toString());
                continue;
            }
            if (!Timestamp.class.equals(field.getType())) continue;
            statement.setTimestamp(i + 1, (Timestamp)field.get(entity));
        }
        int num = statement.executeQuery().getInt(1);
        statement.close();
        if (num > 0) {
            throw new AlreadyExistException(String.format("\u8be5%s\u5df2\u5b58\u5728", table));
        }
        statement = this.connection.prepareStatement(insertSQL);
        for (int i = 0; i < valueList.size(); ++i) {
            Object value = valueList.get(i);
            if (Integer.class.equals(value.getClass())) {
                statement.setInt(i + 1, (Integer)value);
                continue;
            }
            if (String.class.equals(value.getClass())) {
                statement.setString(i + 1, value.toString());
                continue;
            }
            if (!Timestamp.class.equals(value.getClass())) continue;
            statement.setTimestamp(i + 1, (Timestamp)value);
        }
        num = statement.executeUpdate();
        statement.close();
        return num;
    }

    public int delEntity(Object entity, HashMap[] params) throws Exception {
        Class<?> clazz = entity.getClass();
        String table = clazz.getSimpleName();
        String delSQL = String.format("delete from %s where id= ?", table);
        PreparedStatement statement = this.connection.prepareStatement(delSQL);
        statement.setInt(1, (Integer)this.getField(entity, "id"));
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    public int delEntity(Object entity) throws Exception {
        Class<?> clazz = entity.getClass();
        String table = clazz.getSimpleName();
        String delSQL = String.format("delete from %s where id= ?", table);
        PreparedStatement statement = this.connection.prepareStatement(delSQL);
        statement.setInt(1, (Integer)this.getField(entity, "id"));
        int num = statement.executeUpdate();
        statement.close();
        return num;
    }

    private Object getField(Object object, String name) throws Exception {
        Class<?> clazz = object.getClass();
        Field field = clazz.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    public void setField(Object object, String name, Object value) throws Exception {
        Class<?> clazz = object.getClass();
        Field field = clazz.getDeclaredField(name);
        field.setAccessible(true);
        if (value == null && (field.getType() == Integer.class || field.getType() == Integer.TYPE)) {
            value = 0;
        }
        if (field.getType() == Timestamp.class) {
            value = value == null ? Utils.getCurrentDate() : Utils.stringToTimestamp(value.toString());
        }
        field.set(object, value);
    }
}

