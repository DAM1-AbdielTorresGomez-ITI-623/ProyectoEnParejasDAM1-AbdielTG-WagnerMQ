package cr.ac.utn.rota.domain.repository

interface IRotaRepository: IUserRepository, IItemRepository {
    suspend fun <T> transaction(block: suspend () -> T): T
}
