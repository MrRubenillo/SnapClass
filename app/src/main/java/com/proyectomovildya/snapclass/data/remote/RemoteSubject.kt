package com.proyectomovildya.snapclass.data.remote

data class RemoteSubject(
    var id: String = "",
    val name: String = "",
    val adminId: String = "",
    val colorHex: Long = 0,
    val iconName: String = "",
    val createdDate: Long = System.currentTimeMillis(),
    val studentIds: List<String> = emptyList(),
    val photoCount: Int = 0 // <--- NUEVO CAMPO: Contador real
)