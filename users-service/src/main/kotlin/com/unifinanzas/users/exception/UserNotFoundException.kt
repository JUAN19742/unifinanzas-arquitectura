package com.unifinanzas.users.exception

/** The user profile does not exist locally. Maps to 404. */
class UserNotFoundException(message: String = "User not found") : RuntimeException(message)
