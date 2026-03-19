package com.girish.data.model.user

import kotlinx.serialization.Serializable


@Serializable
data class User(
    val userId:Int,
    val name:String,
    val age:Int,
    val email:String,
    val profileImage: String? = null
)

