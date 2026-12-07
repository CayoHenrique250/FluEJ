package com.example.fluej.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fluej.data.model.Project
import com.example.fluej.data.model.ProjectMember
import com.example.fluej.ui.membro.ProjectName

@Dao
interface ProjectDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<Project>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVinculos(vinculos: List<ProjectMember>)

    @Update
    suspend fun updateProject(project: Project)

    @Update
    suspend fun updateVinculo(vinculo: ProjectMember)

    @Query("SELECT * FROM projetos ORDER BY nome COLLATE NOCASE ASC")
    suspend fun getAllProjects(): List<Project>

    @Query("""
        SELECT p.*
        FROM projetos AS p
        INNER JOIN projeto_membros AS pm
            ON p.id = pm.projectId
        WHERE pm.memberId = :memberId
        ORDER BY p.nome COLLATE NOCASE ASC
    """)
    suspend fun getProjectsByMember(memberId: String): List<Project>

    @Query("SELECT * FROM projetos WHERE isSynced = 0")
    suspend fun getProjetosNaoSincronizados(): List<Project>

    @Query("SELECT * FROM projeto_membros WHERE isSynced = 0")
    suspend fun getVinculosNaoSincronizados(): List<ProjectMember>

    @Query("SELECT COUNT(*) FROM projetos WHERE setor = :setor")
    suspend fun contarPorSetor(setor: String): Int

    @Query("SELECT id, nome FROM projetos WHERE id IN (:ids)")
    suspend fun getProjectNamesByIds(ids: List<String>): List<ProjectName>
}
