package com.example.pizzeriaapp.model.pizzeria.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ClienteEntity::class,
        PedidoEntity::class,
        RepartidorEntity::class,
        HistorialPedidoEntity::class,
        UsuarioEntity::class,
        PromocionEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PizzeriaDatabase : RoomDatabase() {

    // DAO DE CLIENTES
    abstract fun clienteDao(): ClienteDao

    // DAO DE PEDIDOS
    abstract fun pedidoDao(): PedidoDao

    // DAO DE REPARTIDORES
    abstract fun repartidorDao(): RepartidorDao

    // DAO DEL HISTORIAL
    abstract fun historialPedidoDao(): HistorialPedidoDao

    // DAO DE USUARIOS
    abstract fun usuarioDao(): UsuarioDao

    // DAO DE PROMOCIONES
    abstract fun promocionDao(): PromocionDao

    companion object {

        @Volatile
        private var INSTANCE: PizzeriaDatabase? = null

        fun obtenerInstancia(context: Context): PizzeriaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PizzeriaDatabase::class.java,
                    "pizzeria_database"
                )
                    .addMigrations(
                        MigracionesPizzeria.MIGRATION_1_2,
                        MigracionesPizzeria.MIGRATION_2_3,
                        MigracionesPizzeria.MIGRATION_3_4
                    )
                    .build()
                    .also { baseDeDatos ->
                        INSTANCE = baseDeDatos
                    }
            }
        }
    }
}
