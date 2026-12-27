package com.eliezer.presencacoral.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginValidacaoTest {

    @Test
    fun aceitaEmailValido() {
        assertTrue(LoginViewModel.emailValido("regente@coral.com"))
        assertTrue(LoginViewModel.emailValido("  bolsista@ufu.br  "))
    }

    @Test
    fun recusaEmailInvalido() {
        assertFalse(LoginViewModel.emailValido("regente"))
        assertFalse(LoginViewModel.emailValido("regente@coral"))
        assertFalse(LoginViewModel.emailValido("re gente@coral.com"))
    }

    @Test
    fun mensagensDeValidacao() {
        assertEquals("Digite seu e-mail.", LoginViewModel.validar("", "123456"))
        assertEquals("E-mail inválido.", LoginViewModel.validar("abc", "123456"))
        assertEquals("Digite sua senha.", LoginViewModel.validar("a@b.com", ""))
        assertNull(LoginViewModel.validar("a@b.com", "123456"))
    }
}
