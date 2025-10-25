package com.example.practicasqlite;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class ManejoBd extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "asistencia_talleres.db";
    private static final int VERSION_BD = 1;
    private static final String TABLA_ASISTENTES = "CREATE TABLE asistentes (" +
            "dni INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "nombre TEXT, " +
            "apellidos TEXT, " +
            "correo TEXT, " +
            "telefono TEXT, " +
            "sexo TEXT, " +
            "taller TEXT)";

    public ManejoBd(@Nullable Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Este método se llama la primera vez que se accede a la BD
        // Aquí se crea la estructura de la tabla
        db.execSQL(TABLA_ASISTENTES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Este método se llama si actualizas la VERSION_BD
        // Por ahora, solo borra la tabla anterior y crea una nueva
        db.execSQL("DROP TABLE IF EXISTS asistentes");
        onCreate(db);
    }
}