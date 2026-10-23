package seg3x02.carhms.application.usecases

import seg3x02.carhms.application.dtos.queries.BrowseHikesQueryDto
import seg3x02.carhms.application.dtos.responses.HikeSummaryDto

interface BrowseHikes {
    /** Liste les randonnées ouvertes et complètes, triées par date (H32), selon les critères donnés. */
    fun browseHikes(query: BrowseHikesQueryDto): List<HikeSummaryDto>
}
