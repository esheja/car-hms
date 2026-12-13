package seg3x02.carhms.infrastructure.persistance.notification

import org.springframework.data.jpa.repository.JpaRepository

interface NotificationJpaRepository : JpaRepository<NotificationJpa, String>