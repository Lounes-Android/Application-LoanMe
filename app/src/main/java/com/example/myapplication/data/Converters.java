package com.example.myapplication.data;

import androidx.room.TypeConverter;

public class Converters {
    @TypeConverter
    public static String fromAssociation(AssociationType type) {
        return type == null ? null : type.name();
    }

    @TypeConverter
    public static AssociationType toAssociation(String value) {
        if (value == null) return null;
        try {
            return AssociationType.valueOf(value);
        } catch (IllegalArgumentException ex) {
            // En cas d'ancienne valeur (ex: "ANTI_GASPILLAGE"), on l’ignore
            return null;
        }
    }
}
