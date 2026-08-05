package com.dddblocker.callblocker

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.dddblocker.callblocker.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val requestRoleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { updateStatus() }

    private val requestContactsPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        Toast.makeText(
            this,
            if (granted) "Permissão de contatos concedida" else "Sem acesso a contatos: contatos de outros DDDs poderão ser bloqueados",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.editDdds.setText(Prefs.getAllowedDDDs(this).joinToString(", "))

        binding.btnAtivar.setOnClickListener { requestScreeningRole() }
        binding.btnPermitirContatos.setOnClickListener { requestContactsPermission.launch(Manifest.permission.READ_CONTACTS) }
        binding.btnSalvarDdds.setOnClickListener { saveDdds() }
        binding.btnAtualizarHistorico.setOnClickListener { loadHistory() }

        updateStatus()
        loadHistory()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun requestScreeningRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)) {
                if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                    requestRoleLauncher.launch(intent)
                } else {
                    Toast.makeText(this, "Já está ativo como app de triagem de chamadas", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Este dispositivo não suporta triagem de chamadas", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(this, "Requer Android 10 ou superior", Toast.LENGTH_LONG).show()
        }
    }

    private fun updateStatus() {
        val active = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
        } else false

        binding.textStatus.text = if (active)
            "Status: ATIVO ✅ (bloqueando DDDs fora da lista permitida)"
        else
            "Status: INATIVO ⚠️ — toque em \"Ativar bloqueio\" abaixo"

        val hasContacts = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
        binding.textContatosStatus.text = if (hasContacts)
            "Contatos: permitidos automaticamente ✅"
        else
            "Contatos: permissão não concedida ⚠️"
    }

    private fun saveDdds() {
        val text = binding.editDdds.text.toString()
        val ddds = text.split(",").map { it.trim() }.filter { it.length == 2 && it.all(Char::isDigit) }.toSet()
        if (ddds.isEmpty()) {
            Toast.makeText(this, "Informe ao menos um DDD válido (ex: 79)", Toast.LENGTH_SHORT).show()
            return
        }
        Prefs.setAllowedDDDs(this, ddds)
        Toast.makeText(this, "DDDs permitidos salvos: ${ddds.joinToString(", ")}", Toast.LENGTH_SHORT).show()
    }

    private fun loadHistory() {
        val log = Prefs.getBlockedLog(this)
        val sdf = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())
        val items = if (log.isEmpty()) listOf("Nenhuma chamada bloqueada ainda")
        else log.map { (number, ddd, ts) -> "${sdf.format(Date(ts))}  •  DDD $ddd  •  $number" }
        binding.listHistorico.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
    }
}
