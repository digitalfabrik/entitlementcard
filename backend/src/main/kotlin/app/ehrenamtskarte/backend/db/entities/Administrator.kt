package app.ehrenamtskarte.backend.db.entities

import app.ehrenamtskarte.backend.graphql.auth.types.Role
import app.ehrenamtskarte.backend.graphql.shared.EAK_BAYERN_PROJECT
import app.ehrenamtskarte.backend.graphql.shared.KOBLENZ_PASS_PROJECT
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.isNotNull
import org.jetbrains.exposed.v1.core.isNull
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass
import org.jetbrains.exposed.v1.datetime.timestamp
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object Administrators : IntIdTable() {
    val email = varchar("email", 254)
    val projectId = optReference("projectId", Projects)
    val regionId = optReference("regionId", Regions)
    val role = varchar("role", 32)
    val passwordHash = binary("passwordHash").nullable()
    val passwordResetKeyHash = binary("passwordResetKeyHash").nullable()
    val passwordResetKeyExpiry = timestamp("passwordResetKeyExpiry").nullable()
    val notificationOnApplication = bool("notificationOnApplication").default(false)
    val notificationOnVerification = bool("notificationOnVerification").default(false)
    val deleted = bool("deleted")

    init {
        val noRegionCompatibleRoles = listOf(
            Role.PROJECT_ADMIN,
            Role.NO_RIGHTS,
            Role.PROJECT_STORE_MANAGER,
            Role.EXTERNAL_VERIFIED_API_USER,
            Role.PROJECT_CREATOR,
        )
        val regionCompatibleRoles = listOf(Role.REGION_MANAGER, Role.REGION_ADMIN, Role.NO_RIGHTS)
        check("role_region_constraint") {
            regionId.isNull().and(role.inList(noRegionCompatibleRoles.map { it.db_value })) or
                regionId.isNotNull().and(role.inList(regionCompatibleRoles.map { it.db_value }))
        }
        check("deletedIfAndOnlyIfNoRights") {
            (deleted eq Op.TRUE and (role eq Role.NO_RIGHTS.db_value)) or
                (deleted eq Op.FALSE and (role neq Role.NO_RIGHTS.db_value))
        }
        check("role_project_constraint") {
            (projectId.isNull() and (role eq Role.PROJECT_CREATOR.db_value)) or
                (projectId.isNotNull() and (role neq Role.PROJECT_CREATOR.db_value))
        }
        uniqueIndex(customIndexName = "email_lower_idx", functions = listOf(email.lowerCase()))
    }
}

class AdministratorEntity(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<AdministratorEntity>(Administrators)

    var email by Administrators.email
    var projectId by Administrators.projectId
    var regionId by Administrators.regionId
    var role by Administrators.role

    /**
     * Null for administrators created via the admin portal (`createAdministrator`)
     * until they set a password via the welcome mail or the password reset link.
     */
    var passwordHash by Administrators.passwordHash
    var passwordResetKeyHash by Administrators.passwordResetKeyHash
    var passwordResetKeyExpiry by Administrators.passwordResetKeyExpiry
    var notificationOnApplication by Administrators.notificationOnApplication
    var notificationOnVerification by Administrators.notificationOnVerification
    var deleted by Administrators.deleted

    val project by ProjectEntity optionalReferencedOn Administrators.projectId

    fun hasRole(role: Role, vararg other: Role): Boolean =
        this.role == role.db_value || other.any { this.role == it.db_value }

    fun isInProject(project: String): Boolean = this.project?.label == project

    fun isInProject(projectId: Int): Boolean = this.projectId?.value == projectId

    fun isInRegion(regionId: Int): Boolean = this.regionId?.value == regionId
}

fun AdministratorEntity.mayCreateCardInRegion(regionId: Int): Boolean =
    isInRegion(regionId) && hasRole(Role.REGION_MANAGER, Role.REGION_ADMIN)

fun AdministratorEntity.mayDeleteCardInRegion(regionId: Int): Boolean =
    isInRegion(regionId) && hasRole(Role.REGION_MANAGER, Role.REGION_ADMIN)

fun AdministratorEntity.mayViewApplicationsInRegion(regionId: Int): Boolean =
    isInRegion(regionId) && hasRole(Role.REGION_MANAGER, Role.REGION_ADMIN)

fun AdministratorEntity.mayUpdateApplicationsInRegion(regionId: Int): Boolean =
    isInRegion(regionId) && hasRole(Role.REGION_MANAGER, Role.REGION_ADMIN)

fun AdministratorEntity.mayDeleteApplicationsInRegion(regionId: Int): Boolean =
    isInRegion(regionId) && hasRole(Role.REGION_MANAGER, Role.REGION_ADMIN)

fun AdministratorEntity.mayUpdateSettingsInRegion(regionId: Int): Boolean =
    isInRegion(regionId) && hasRole(Role.REGION_ADMIN)

fun AdministratorEntity.mayViewUsersInProject(projectId: Int): Boolean =
    isInProject(projectId) && hasRole(Role.PROJECT_ADMIN)

fun AdministratorEntity.mayViewAllProjects(): Boolean = hasRole(Role.PROJECT_CREATOR)

fun AdministratorEntity.mayViewProjectAdminsOfAllProjects(): Boolean = hasRole(Role.PROJECT_CREATOR)

fun AdministratorEntity.mayViewUsersInRegion(region: RegionEntity): Boolean =
    mayViewUsersInProject(region.projectId.value) ||
        (hasRole(Role.REGION_ADMIN) && isInRegion(region.id.value))

fun AdministratorEntity.maySendMailsInRegion(regionId: Int): Boolean =
    isInRegion(regionId) && hasRole(Role.REGION_MANAGER, Role.REGION_ADMIN)

fun AdministratorEntity.mayViewCardStatisticsInProject(projectId: Int): Boolean =
    isInProject(projectId) && hasRole(Role.PROJECT_ADMIN)

fun AdministratorEntity.mayViewCardStatisticsInRegion(regionId: Int): Boolean =
    hasRole(Role.REGION_ADMIN) && isInRegion(regionId)

fun AdministratorEntity.mayCreateUser(
    newAdminProjectId: Int,
    newAdminRole: Role,
    newAdminRegion: RegionEntity?,
): Boolean =
    when {
        hasRole(Role.PROJECT_CREATOR) &&
            newAdminRole == Role.PROJECT_ADMIN &&
            newAdminRegion == null -> true
        hasRole(Role.PROJECT_ADMIN) &&
            isInProject(newAdminProjectId) &&
            newAdminRole == Role.EXTERNAL_VERIFIED_API_USER &&
            // TODO Remove nested transaction
            transaction { isInProject(EAK_BAYERN_PROJECT) } -> true
        hasRole(Role.PROJECT_ADMIN) &&
            isInProject(newAdminProjectId) &&
            newAdminRole !in setOf(Role.NO_RIGHTS, Role.PROJECT_CREATOR, Role.EXTERNAL_VERIFIED_API_USER) -> true
        hasRole(Role.REGION_ADMIN) &&
            isInProject(newAdminProjectId) &&
            newAdminRegion != null &&
            regionId == newAdminRegion.id &&
            newAdminRole in setOf(Role.REGION_ADMIN, Role.REGION_MANAGER) -> true
        else -> false
    }

fun AdministratorEntity.mayEditUser(
    existingAdmin: AdministratorEntity,
    newAdminProjectId: Int,
    newAdminRole: Role,
    newAdminRegion: RegionEntity?,
): Boolean =
    when {
        hasRole(Role.PROJECT_CREATOR) &&
            existingAdmin.hasRole(Role.PROJECT_ADMIN) &&
            newAdminRole == Role.PROJECT_ADMIN &&
            newAdminRegion == null -> true
        hasRole(Role.PROJECT_ADMIN) &&
            isInProject(newAdminProjectId) &&
            existingAdmin.isInProject(newAdminProjectId) &&
            newAdminRole == Role.EXTERNAL_VERIFIED_API_USER &&
            // TODO Remove nested transaction
            transaction { isInProject(EAK_BAYERN_PROJECT) } -> true
        hasRole(Role.PROJECT_ADMIN) &&
            isInProject(newAdminProjectId) &&
            existingAdmin.isInProject(newAdminProjectId) &&
            newAdminRole !in setOf(Role.NO_RIGHTS, Role.PROJECT_CREATOR, Role.EXTERNAL_VERIFIED_API_USER) -> true
        hasRole(Role.REGION_ADMIN) &&
            isInProject(newAdminProjectId) &&
            existingAdmin.isInProject(newAdminProjectId) &&
            existingAdmin.regionId == regionId &&
            newAdminRegion != null &&
            regionId == newAdminRegion.id &&
            newAdminRole in setOf(Role.REGION_ADMIN, Role.REGION_MANAGER) -> true
        else -> false
    }

fun AdministratorEntity.mayDeleteUser(existingAdmin: AdministratorEntity): Boolean =
    when {
        hasRole(Role.PROJECT_CREATOR) &&
            existingAdmin.hasRole(Role.PROJECT_ADMIN) -> true
        hasRole(Role.PROJECT_ADMIN) &&
            projectId != null &&
            projectId == existingAdmin.projectId -> true
        hasRole(Role.REGION_ADMIN) &&
            projectId != null &&
            projectId == existingAdmin.projectId &&
            existingAdmin.regionId == regionId -> true
        else -> false
    }

fun AdministratorEntity.mayCreateProject(): Boolean = hasRole(Role.PROJECT_CREATOR)

fun AdministratorEntity.mayUpdateStoresInProject(projectId: Int): Boolean =
    isInProject(projectId) && hasRole(Role.PROJECT_STORE_MANAGER)

fun AdministratorEntity.mayViewFreinetAgencyInformationInRegion(regionId: Int): Boolean =
    hasRole(Role.REGION_ADMIN) && isInRegion(regionId) && isInProject(EAK_BAYERN_PROJECT)

fun AdministratorEntity.mayUpdateFreinetAgencyInformationInRegion(regionId: Int): Boolean =
    hasRole(Role.REGION_ADMIN) && isInRegion(regionId) && isInProject(EAK_BAYERN_PROJECT)

fun AdministratorEntity.mayAddApiTokensInProject(): Boolean =
    transaction {
        (hasRole(Role.PROJECT_ADMIN) && isInProject(KOBLENZ_PASS_PROJECT)) ||
            (hasRole(Role.EXTERNAL_VERIFIED_API_USER) && isInProject(EAK_BAYERN_PROJECT))
    }

fun AdministratorEntity.mayViewApiMetadataInProject(): Boolean =
    hasRole(Role.PROJECT_ADMIN) || hasRole(Role.EXTERNAL_VERIFIED_API_USER)

fun AdministratorEntity.mayDeleteApiTokensInProject(): Boolean =
    hasRole(Role.PROJECT_ADMIN) || hasRole(Role.EXTERNAL_VERIFIED_API_USER)

fun AdministratorEntity.mayViewHashingPepper(): Boolean =
    transaction {
        isInProject(KOBLENZ_PASS_PROJECT) && hasRole(Role.PROJECT_ADMIN)
    }
