package cr.ac.utn.rota

import cr.ac.utn.rota.viewmodel.RequestError

object RequestUi {
    fun errorLabel(error: RequestError): Int {
        return when (error) {
            RequestError.NOT_FOUND -> R.string.rota_request_not_found
            RequestError.NOT_ALLOWED -> R.string.rota_request_forbidden
            RequestError.UNAVAILABLE -> R.string.rota_request_unavailable
            RequestError.DUPLICATE -> R.string.rota_request_duplicate
            RequestError.INVALID_STATUS -> R.string.rota_request_invalid_status
        }
    }
}
