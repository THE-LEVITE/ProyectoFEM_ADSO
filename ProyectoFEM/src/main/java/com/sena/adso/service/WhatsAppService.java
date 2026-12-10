package com.sena.adso.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class WhatsAppService {

    @Value("${twilio.account_sid}")
    private String accountSid;

    @Value("${twilio.auth_token}")
    private String authToken;

    @Value("${twilio.from_number}")
    private String fromNumber;

    // Retornamos un booleano para saber si se envió o no
    public boolean enviarMensaje(String numeroDestino, String mensaje) {
        try {
            Twilio.init(accountSid, authToken);

            String destino = numeroDestino.startsWith("whatsapp:") ? numeroDestino : "whatsapp:+" + numeroDestino;
            String origen = fromNumber.startsWith("whatsapp:") ? fromNumber : "whatsapp:" + fromNumber;

            Message.creator(
                    new PhoneNumber(destino),
                    new PhoneNumber(origen),
                    mensaje
            ).create();

            System.out.println("✅ WhatsApp enviado con éxito.");
            return true;
        } catch (Exception e) {
            System.err.println("❌ Error al enviar WhatsApp: " + e.getMessage());
            return false;
        }
    }
}