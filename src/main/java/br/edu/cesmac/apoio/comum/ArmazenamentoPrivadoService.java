package br.edu.cesmac.apoio.comum;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ArmazenamentoPrivadoService {

    private static final long MAX_PDF_BYTES = 10L * 1024L * 1024L;
    private static final byte[] PDF_SIGNATURE = new byte[] {0x25, 0x50, 0x44, 0x46, 0x2D}; // %PDF-

    private final Path raizPrivada;

    public ArmazenamentoPrivadoService(@Value("${app.storage.private-dir:./storage-privado}") String privateDir) {
        this.raizPrivada = Path.of(privateDir).toAbsolutePath().normalize();
    }

    /**
     * Valida extensão .pdf, tamanho e assinatura mágica (%PDF-) antes de persistir fora da raiz pública (ADR 0003).
     */
    public String salvarPdfPrivado(String subpasta, MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("Arquivo PDF obrigatório.");
        }
        if (arquivo.getSize() > MAX_PDF_BYTES) {
            throw new RegraNegocioException("O arquivo PDF excede o limite de 10 MB.");
        }

        String nomeOriginal = arquivo.getOriginalFilename();
        if (nomeOriginal == null || !nomeOriginal.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new RegraNegocioException("Apenas arquivos com extensão .pdf são aceitos.");
        }

        validarAssinaturaPdf(arquivo);

        String nomeSeguro = UUID.randomUUID() + ".pdf";
        Path destino = resolverSeguro(subpasta + "/" + nomeSeguro);

        try {
            Files.createDirectories(destino.getParent());
            try (InputStream in = arquivo.getInputStream()) {
                Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
            }
            return raizPrivada.relativize(destino).toString().replace("\\", "/");
        } catch (IOException ex) {
            throw new IllegalStateException("Falha ao armazenar documento privado.", ex);
        }
    }

    public InputStreamResource abrirRecursoPrivado(String caminhoRelativo) {
        if (caminhoRelativo == null || caminhoRelativo.isBlank()) {
            throw new RecursoNaoEncontradoException("Documento não encontrado.");
        }
        Path arquivo = resolverSeguro(caminhoRelativo);
        if (!Files.exists(arquivo) || !Files.isRegularFile(arquivo)) {
            throw new RecursoNaoEncontradoException("Arquivo PDF ainda não disponível no armazenamento privado.");
        }
        try {
            return new InputStreamResource(Files.newInputStream(arquivo));
        } catch (IOException ex) {
            throw new IllegalStateException("Falha ao abrir documento privado.", ex);
        }
    }

    private void validarAssinaturaPdf(MultipartFile arquivo) {
        try (InputStream in = arquivo.getInputStream()) {
            byte[] cabecalho = in.readNBytes(PDF_SIGNATURE.length);
            if (cabecalho.length < PDF_SIGNATURE.length) {
                throw new RegraNegocioException("O arquivo enviado não é um PDF válido.");
            }
            for (int i = 0; i < PDF_SIGNATURE.length; i++) {
                if (cabecalho[i] != PDF_SIGNATURE[i]) {
                    throw new RegraNegocioException("Conteúdo inválido: o arquivo não corresponde a um PDF legítimo.");
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("Falha ao inspecionar assinatura do arquivo PDF.", ex);
        }
    }

    private Path resolverSeguro(String caminhoRelativo) {
        Path resolvido = raizPrivada.resolve(caminhoRelativo).normalize();
        if (!resolvido.startsWith(raizPrivada)) {
            throw new RegraNegocioException("Caminho de arquivo inválido.");
        }
        return resolvido;
    }
}
