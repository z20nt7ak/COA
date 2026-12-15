%dw 2.0
ns soap http://schemas.xmlsoap.org/soap/envelope/
ns labs urn:labs

var routes = {
    "GET /lab-works":                    {operation: "listLabWorks", status: 200},
    "POST /lab-works":                   {operation: "createLabWork", status: 201},
    "POST /lab-works/search":            {operation: "searchLabWorks", status: 200},
    "GET /lab-works/by-min-id":          {operation: "getLabWorkByMinId", status: 200},
    "GET /lab-works/by-max-difficulty":  {operation: "getLabWorksByMaxDifficulty", status: 200},
    "GET /lab-works/group-by-name":      {operation: "groupLabWorksByName", status: 200},
    "GET /lab-works/{id}":               {operation: "getLabWork", status: 200},
    "PUT /lab-works/{id}":               {operation: "updateLabWork", status: 200},
    "DELETE /lab-works/{id}":            {operation: "deleteLabWork", status: 204},
    "GET /disciplines":                  {operation: "listDisciplines", status: 200},
    "POST /disciplines":                 {operation: "createDiscipline", status: 201},
    "POST /disciplines/search":          {operation: "searchDisciplines", status: 200},
    "GET /disciplines/{id}":             {operation: "getDiscipline", status: 200},
    "PUT /disciplines/{id}":             {operation: "updateDiscipline", status: 200},
    "DELETE /disciplines/{id}":          {operation: "deleteDiscipline", status: 204}
}

fun route(method, path) = do {
    var parts = path splitBy "/"
    var candidate = parts[2] default ""
    var entityPath = sizeOf(parts) == 3 and
        (["lab-works", "disciplines"] contains (parts[1] default "")) and
        not (["search", "by-min-id", "by-max-difficulty", "group-by-name"] contains candidate)
    var pathKey = if (entityPath) "/" ++ parts[1] ++ "/{id}" else path
    var entry = routes[(method ++ " " ++ pathKey)]
    ---
    if (entry == null) null
    else entry ++ {resource: parts[1], id: if (entityPath) candidate else null}
}

fun soapRequest(operation, id, query, body) = {
    soap#Envelope: {
        soap#Body: operation match {
            case "listLabWorks" -> {labs#listLabWorksRequest: {}}
            case "createLabWork" -> {labs#createLabWorkRequest: {labs#labWork: labInput(body)}}
            case "searchLabWorks" -> {labs#searchLabWorksRequest: {labs#filter: labFilter(body)}}
            case "getLabWorkByMinId" -> {labs#getLabWorkByMinIdRequest: {}}
            case "getLabWorksByMaxDifficulty" -> {labs#getLabWorksByMaxDifficultyRequest: paging(query)}
            case "groupLabWorksByName" -> {labs#groupLabWorksByNameRequest: paging(query)}
            case "getLabWork" -> {labs#getLabWorkRequest: {labs#id: id}}
            case "updateLabWork" -> {labs#updateLabWorkRequest: {labs#id: id, labs#labWork: labInput(body)}}
            case "deleteLabWork" -> {labs#deleteLabWorkRequest: {labs#id: id}}
            case "listDisciplines" -> {labs#listDisciplinesRequest: {}}
            case "createDiscipline" -> {labs#createDisciplineRequest: {labs#discipline: disciplineInput(body)}}
            case "searchDisciplines" -> {labs#searchDisciplinesRequest: {labs#filter: disciplineFilter(body)}}
            case "getDiscipline" -> {labs#getDisciplineRequest: {labs#id: id}}
            case "updateDiscipline" -> {labs#updateDisciplineRequest: {labs#id: id, labs#discipline: disciplineInput(body)}}
            case "deleteDiscipline" -> {labs#deleteDisciplineRequest: {labs#id: id}}
        }
    }
}

fun paging(q) = {
    (labs#page: q.page) if (q.page != null and q.page != ""),
    (labs#size: q.size) if (q.size != null and q.size != "")
}

fun labInput(body) = {
    labs#name: body.name,
    labs#coordinates: {labs#x: body.coordinates.x, labs#y: body.coordinates.y},
    labs#minimalPoint: body.minimalPoint,
    (labs#difficulty: body.difficulty) if (body.difficulty != null),
    (labs#discipline: {labs#id: body.discipline.id}) if (body.discipline != null)
}

fun disciplineInput(body) = {labs#name: body.name, labs#practiceHours: body.practiceHours}

fun idList(ids) = {(ids map ((id) -> {labs#id: id}))}
fun sortList(criteria) = {(criteria map ((item) -> {
    labs#criterion: {labs#field: item.field, labs#direction: item.direction}
}))}

fun labFilter(body) = paging(body) ++ {
    (labs#sortBy: body.sortBy) if (body.sortBy != null),
    (labs#sortType: body.sortType) if (body.sortType != null),
    (labs#sort: sortList(body.sort)) if (body.sort != null),
    (labs#id: idList(body.id)) if (body.id != null),
    (labs#name: body.name) if (body.name != null),
    (labs#xFrom: body.xFrom) if (body.xFrom != null),
    (labs#xTo: body.xTo) if (body.xTo != null),
    (labs#yFrom: body.yFrom) if (body.yFrom != null),
    (labs#yTo: body.yTo) if (body.yTo != null),
    (labs#creationDateFrom: body.creationDateFrom) if (body.creationDateFrom != null),
    (labs#creationDateTo: body.creationDateTo) if (body.creationDateTo != null),
    (labs#dateTimeZone: body.dateTimeZone) if (body.dateTimeZone != null),
    (labs#minimalPointFrom: body.minimalPointFrom) if (body.minimalPointFrom != null),
    (labs#minimalPointTo: body.minimalPointTo) if (body.minimalPointTo != null),
    (labs#difficulty: body.difficulty) if (body.difficulty != null),
    (labs#hasDifficulty: body.hasDifficulty) if (body.hasDifficulty != null),
    (labs#hasDiscipline: body.hasDiscipline) if (body.hasDiscipline != null),
    (labs#disciplineIds: idList(body.disciplineIds)) if (body.disciplineIds != null),
    (labs#disciplineName: body.disciplineName) if (body.disciplineName != null),
    (labs#disciplinePracticeHoursFrom: body.disciplinePracticeHoursFrom) if (body.disciplinePracticeHoursFrom != null),
    (labs#disciplinePracticeHoursTo: body.disciplinePracticeHoursTo) if (body.disciplinePracticeHoursTo != null),
    (labs#disciplineLabsCountFrom: body.disciplineLabsCountFrom) if (body.disciplineLabsCountFrom != null),
    (labs#disciplineLabsCountTo: body.disciplineLabsCountTo) if (body.disciplineLabsCountTo != null)
}

fun disciplineFilter(body) = paging(body) ++ {
    (labs#sortBy: body.sortBy) if (body.sortBy != null),
    (labs#sortDirection: body.sortDirection) if (body.sortDirection != null),
    (labs#sort: sortList(body.sort)) if (body.sort != null),
    (labs#ids: idList(body.ids)) if (body.ids != null),
    (labs#name: body.name) if (body.name != null),
    (labs#practiceHoursFrom: body.practiceHoursFrom) if (body.practiceHoursFrom != null),
    (labs#practiceHoursTo: body.practiceHoursTo) if (body.practiceHoursTo != null),
    (labs#labsCountFrom: body.labsCountFrom) if (body.labsCountFrom != null),
    (labs#labsCountTo: body.labsCountTo) if (body.labsCountTo != null)
}

fun discipline(item) = {
    id: item.id as Number,
    name: item.name,
    practiceHours: item.practiceHours as Number,
    labsCount: item.labsCount as Number
}

fun labWork(item) = {
    id: item.id as Number,
    name: item.name,
    coordinates: {x: item.coordinates.x as Number, y: item.coordinates.y as Number},
    creationDate: item.creationDate,
    minimalPoint: item.minimalPoint as Number,
    difficulty: item.difficulty default null,
    discipline: if (item.discipline == null) null else discipline(item.discipline)
}

fun group(item) = {name: item.name, count: item.count as Number}

fun page(item, convert) = {
    content: (item.*content default []) map ((entry) -> convert(entry)),
    page: item.page as Number,
    size: item.size as Number,
    totalElements: item.totalElements as Number,
    totalPages: item.totalPages as Number
}

fun restResponse(operation, body) = do {
    var response = body[(operation ++ "Response")]
    ---
    operation match {
        case "listLabWorks" -> (response.*labWork default []) map ((item) -> labWork(item))
        case "listDisciplines" -> (response.*discipline default []) map ((item) -> discipline(item))
        case "searchLabWorks" -> page(response.page, (item) -> labWork(item))
        case "getLabWorksByMaxDifficulty" -> page(response.page, (item) -> labWork(item))
        case "searchDisciplines" -> page(response.page, (item) -> discipline(item))
        case "groupLabWorksByName" -> page(response.page, (item) -> group(item))
        else -> if (response.labWork != null) labWork(response.labWork) else discipline(response.discipline)
    }
}
