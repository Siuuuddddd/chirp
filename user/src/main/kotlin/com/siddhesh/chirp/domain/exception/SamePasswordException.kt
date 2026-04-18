package com.siddhesh.chirp.domain.exception

class SamePasswordException: RuntimeException("Your new password cannot be same as your old password") {
}