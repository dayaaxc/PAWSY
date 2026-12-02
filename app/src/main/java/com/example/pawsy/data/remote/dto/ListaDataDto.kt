package com.example.pawsy.data.remote.dto

// Igual que LibrosDataDto del ejemplo, pero genérico para reutilizarlo en todas las listas
data class ListaDataDto<T>(
    val items : List<T>,
    val nextKey : String?
)
