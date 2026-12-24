package com.iridium.iridiumteams.database.types;

import com.iridium.iridiumteams.database.NamedWorldLocation;
import com.j256.ormlite.field.FieldType;
import com.j256.ormlite.field.SqlType;
import com.j256.ormlite.field.types.StringType;
import org.bukkit.Location;

import java.sql.SQLException;

public class LocationType extends StringType {

    private static final LocationType instance = new LocationType();

    public static LocationType getSingleton() {
        return instance;
    }

    protected LocationType() {
        super(SqlType.STRING, new Class<?>[] { Location.class });
    }

    @Override
    public Object sqlArgToJava(FieldType fieldType, Object sqlArg, int columnPos) throws SQLException {
        String value = (String) super.sqlArgToJava(fieldType, sqlArg, columnPos);
        return NamedWorldLocation.deserialize(value);
    }

    @Override
    public Object javaToSqlArg(FieldType fieldType, Object object) throws SQLException {
        return super.javaToSqlArg(fieldType, NamedWorldLocation.serialize((Location) object));
    }
    
}
