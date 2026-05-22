package com.fag.auditor_dlq;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ServicoAuditorDlqApplicationTests {

	@Test
	void mainClass_deveExistir() {
		assertDoesNotThrow(() -> Class.forName("com.fag.auditor_dlq.ServicoAuditorDlqApplication"));
	}

}
