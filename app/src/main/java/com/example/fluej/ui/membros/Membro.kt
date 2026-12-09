package com.example.fluej.ui.membros

import com.example.fluej.data.model.Member

data class Membro(
    val nome: String,
    val cargo: String,
    val pontos: Int,
    val ativo: Boolean,
    val id: String = "",
    val setor: String = ""
)

data class MemberLong(
    val id: String,
    val name: String,
    val role: String,
    val department: String,
    val cpf: String,
    val birthDate: String,
    val email: String,
    val phone: String,
    val active: Boolean
) {
    companion object {
        fun fromMember(member: Member) = MemberLong(
            id = member.id,
            name = member.nome,
            role = member.cargo,
            department = member.setor,
            cpf = member.cpf,
            birthDate = member.dataNascimento,
            email = member.email,
            phone = member.telefone,
            active = member.ativo
        )
    }
}