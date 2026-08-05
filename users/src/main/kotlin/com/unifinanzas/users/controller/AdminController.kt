package com.unifinanzas.users.controller

import com.unifinanzas.users.dto.UpdateStatusRequest
import com.unifinanzas.users.dto.UserResponse
import com.unifinanzas.users.service.UserService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/admin/users")
class AdminController(private val userService: UserService) {

    @GetMapping
    fun listUsers(): List<UserResponse> = userService.listAll()

    @PatchMapping("/{id}/status")
    fun updateStatus(@PathVariable id: Long, @RequestBody request: UpdateStatusRequest): UserResponse =
        userService.updateStatus(id, request.active)
}
