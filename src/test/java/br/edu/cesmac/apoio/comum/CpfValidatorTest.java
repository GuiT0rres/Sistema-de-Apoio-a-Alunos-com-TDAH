package br.edu.cesmac.apoio.comum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CpfValidatorTest {

    @Test
    void deveNormalizarCpfComDigitosVerificadoresValidos() {
        // Preparar & Executar
        String normalizado = CpfValidator.normalizarEValidar("52998224725");

        // Verificar
        assertEquals("529.982.247-25", normalizado);
    }

    @Test
    void deveRejeitarCpfComTodosOsDigitosIguais() {
        assertThrows(RegraNegocioException.class, () -> CpfValidator.normalizarEValidar("000.000.000-00"));
    }

    @Test
    void deveRejeitarCpfComDigitoVerificadorInvalido() {
        assertThrows(RegraNegocioException.class, () -> CpfValidator.normalizarEValidar("529.982.247-00"));
    }
}
