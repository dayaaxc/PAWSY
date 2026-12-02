package com.example.pawsy.data.local

import com.example.pawsy.domain.model.Producto
import com.example.pawsy.domain.model.Servicio

// Catálogos fijos de la clínica (antes venían de AWS, ahora están en la app)
object DatosLocales {

    val SERVICIOS = listOf(
        Servicio("serv-01", "Consulta veterinaria general", "Evaluación clínica completa y diagnóstico", 60.0, 30),
        Servicio("serv-02", "Vacunación", "Aplicación de vacuna + control de carnet digital", 45.0, 20),
        Servicio("serv-03", "Desparasitación", "Interna y externa según peso de la mascota", 35.0, 15),
        Servicio("serv-04", "Baño y corte", "Baño medicado, corte de pelo, uñas y oídos", 55.0, 90),
        Servicio("serv-05", "Control post-operatorio", "Revisión de herida y retiro de puntos", 40.0, 20),
        Servicio("serv-06", "Limpieza dental", "Profilaxis dental con ultrasonido", 120.0, 60)
    )

    val PRODUCTOS = listOf(
        Producto("prod-01", "Royal Canin Puppy Medium 3kg", "Alimentos", "Alimento súper premium para cachorros", 119.90, 15, false),
        Producto("prod-02", "Pro Plan Gato Adulto 1.5kg", "Alimentos", "Alimento balanceado con pollo", 79.50, 12, false),
        Producto("prod-03", "NexGard Spectra 7.5-15kg", "Farmacia", "Antiparasitario masticable", 89.00, 10, true),
        Producto("prod-04", "Bravecto 10-20kg", "Farmacia", "Antipulgas y garrapatas por 3 meses", 145.00, 8, true),
        Producto("prod-05", "Kong Classic Mediano", "Juguetes", "Goma ultra resistente para morder", 49.90, 20, false),
        Producto("prod-06", "Pelota con cuerda", "Juguetes", "Juguete de algodón para jalar", 19.90, 30, false),
        Producto("prod-07", "Shampoo Avena y Aloe 500ml", "Higiene", "Fórmula suave sin lágrimas", 34.90, 18, false),
        Producto("prod-08", "Arena aglomerante 10kg", "Higiene", "Control de olores para gatos", 42.00, 14, false),
        Producto("prod-09", "Collar con placa QR", "Accesorios", "Placa con los datos de tu mascota", 39.90, 25, false),
        Producto("prod-10", "Cama ortopédica M", "Accesorios", "Espuma viscoelástica lavable", 159.00, 6, false)
    )
}
