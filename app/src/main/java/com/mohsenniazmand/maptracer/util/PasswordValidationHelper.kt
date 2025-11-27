package com.mohsenniazmand.maptracer.util

import com.mohsenniazmand.maptracer.data.IS_DEVELOPMENT_MODE

/**
 * Helper class for password validation logic
 * Reusable across SignUpScreen, ResetPasswordScreen, and other password-related screens
 */
object PasswordValidationHelper {
    
    /**
     * Validates password and returns error message if invalid
     * @param password The password to validate
     * @param passwordLabel The label text for the password field (for error messages)
     * @param isRequiredText The "is required" text
     * @param mustBeAtLeast8CharactersText The "must be at least 8 characters" text
     * @param mustContainUppercaseLowercaseText The "must contain uppercase and lowercase" text
     * @return Error message if invalid, empty string if valid
     */
    fun validatePassword(
        password: String,
        passwordLabel: String,
        isRequiredText: String,
        mustBeAtLeast8CharactersText: String,
        mustContainUppercaseLowercaseText: String
    ): String {
        if (password.isBlank()) {
            return "$passwordLabel $isRequiredText"
        }
        
        if (!IS_DEVELOPMENT_MODE) {
            val passwordMinLengthMet = password.length >= 8
            val passwordHasUppercase = password.any { it.isUpperCase() }
            val passwordHasLowercase = password.any { it.isLowerCase() }
            val passwordRequirementsMet = passwordMinLengthMet && passwordHasUppercase && passwordHasLowercase
            
            if (!passwordRequirementsMet) {
                return "$passwordLabel $mustBeAtLeast8CharactersText"
            }
        }
        
        return ""
    }
    
    /**
     * Validates confirm password and returns error message if invalid
     * @param password The original password
     * @param confirmPassword The confirm password to validate
     * @param confirmPasswordLabel The label text for the confirm password field
     * @param isRequiredText The "is required" text
     * @param passwordsNotEqualText The "passwords are not equal" text
     * @return Error message if invalid, empty string if valid
     */
    fun validateConfirmPassword(
        password: String,
        confirmPassword: String,
        confirmPasswordLabel: String,
        isRequiredText: String,
        passwordsNotEqualText: String
    ): String {
        if (confirmPassword.isBlank()) {
            return "$confirmPasswordLabel $isRequiredText"
        }
        
        // Password match should always be checked (both in development and production)
        if (password != confirmPassword) {
            return passwordsNotEqualText
        }
        
        return ""
    }
    
    /**
     * Checks if password meets all requirements (for UI indicators)
     * @param password The password to check
     * @return PasswordRequirements object with individual requirement statuses
     */
    fun checkPasswordRequirements(password: String): PasswordRequirements {
        return PasswordRequirements(
            minLengthMet = password.length >= 8,
            hasUppercase = password.any { it.isUpperCase() },
            hasLowercase = password.any { it.isLowerCase() }
        )
    }
    
    /**
     * Checks if all password requirements are met
     * @param password The password to check
     * @return true if all requirements are met, false otherwise
     */
    fun arePasswordRequirementsMet(password: String): Boolean {
        val requirements = checkPasswordRequirements(password)
        return requirements.minLengthMet && requirements.hasUppercase && requirements.hasLowercase
    }
}

/**
 * Data class to hold password requirement statuses
 */
data class PasswordRequirements(
    val minLengthMet: Boolean,
    val hasUppercase: Boolean,
    val hasLowercase: Boolean
) {
    val allMet: Boolean
        get() = minLengthMet && hasUppercase && hasLowercase
}

