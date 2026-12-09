package seg3x02.carhms.domain.commun

// Lancée quand une règle du club n'est pas respectée. Le message explique pourquoi.
class RegleMetierException(message: String) : RuntimeException(message)
