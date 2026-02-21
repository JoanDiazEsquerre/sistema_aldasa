package com.model.aldasa.contrato.bean;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.*;
import javax.mail.internet.*;

import org.primefaces.model.StreamedContent;

import java.io.*;
import java.util.Properties;

public class CorreoService {

	public void enviarCorreoConAdjunto(String destinatario, String[] ccList, String asunto, String mensaje, StreamedContent archivoAdjunto) throws Exception {

        // Configuración del servidor SMTP
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.office365.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");

        // Usuario y contraseña de tu cuenta de correo (debes reemplazar)
        final String usuarioCorreo = "sistemas@aldasainmobiliaria.com";
        final String contrasenaCorreo = "2024@@s1st3m4s"; // Usa contraseña de aplicación si es Gmail

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(usuarioCorreo, contrasenaCorreo);
            }
        });

        // Crear mensaje
        Message mensajeCorreo = new MimeMessage(session);
        mensajeCorreo.setFrom(new InternetAddress(usuarioCorreo));
        mensajeCorreo.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));

        // Añadir CC si hay
        if (ccList != null && ccList.length > 0) {
            Address[] ccAddresses = new Address[ccList.length];
            for (int i = 0; i < ccList.length; i++) {
                ccAddresses[i] = new InternetAddress(ccList[i]);
            }
            mensajeCorreo.setRecipients(Message.RecipientType.CC, ccAddresses);
        }

        mensajeCorreo.setSubject(asunto);

        // Parte del mensaje
        MimeBodyPart cuerpoMensaje = new MimeBodyPart();
        cuerpoMensaje.setText(mensaje, "utf-8");

        // Parte del archivo adjunto
        MimeBodyPart adjunto = new MimeBodyPart();

        // Convertimos el StreamedContent a un archivo temporal
        InputStream is = archivoAdjunto.getStream();
        File tempFile = File.createTempFile("tempAdjunto", ".docx"); // o el formato correcto
        try (OutputStream os = new FileOutputStream(tempFile)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
        }

        DataSource source = new FileDataSource(tempFile);
        adjunto.setDataHandler(new DataHandler(source));
        adjunto.setFileName(archivoAdjunto.getName());

        // Unir todo en un multipart
        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(cuerpoMensaje);
        multipart.addBodyPart(adjunto);

        mensajeCorreo.setContent(multipart);

        // Enviar
        Transport.send(mensajeCorreo);

        // Eliminar el archivo temporal
        tempFile.delete();
    }
}

