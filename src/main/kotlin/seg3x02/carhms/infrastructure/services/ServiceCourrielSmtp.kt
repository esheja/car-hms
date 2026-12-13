package seg3x02.carhms.infrastructure.services

import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Component
import seg3x02.carhms.application.services.ServiceCourriel

// Envoie les courriels par SMTP (Mailpit pendant le développement et la démo).
// Si le serveur ne répond pas, l'exception remonte : EnvoiCourriel marque alors
// la notification « à renvoyer » et le cas d'utilisation continue (H20).
@Component
class ServiceCourrielSmtp(private val mailSender: JavaMailSender) : ServiceCourriel {

    override fun envoyer(destinataire: String, sujet: String, contenu: String) {
        val message = SimpleMailMessage()
        message.from = "noreply@cairn.ca"
        message.setTo(destinataire)
        message.subject = sujet
        message.text = contenu
        mailSender.send(message)
    }
}