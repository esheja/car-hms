package seg3x02.carhms.application.services

// Service de courriel externe. Lance une exception si le service ne répond pas (H20).
interface ServiceCourriel {
    fun envoyer(destinataire: String, sujet: String, contenu: String)
}
