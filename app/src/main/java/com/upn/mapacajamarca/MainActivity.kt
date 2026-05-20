package com.upn.mapacajamarca

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

private val appcompat: Any

class MainActivity : AppCompatActivity() {

    companion object {
        private const val PERMISO_UBICACION = 100
        private const val LAT_CAJAMARCA = -7.1617
        private const val LON_CAJAMARCA = -78.5127
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnVerMapa = findViewById<Button>(R.id.btnVerMapa)
        val btnVerUbicacion = findViewById<Button>(R.id.btnVerUbicacion)

        btnVerMapa.setOnClickListener { abrirMapaCajamarca() }
        btnVerUbicacion.setOnClickListener { verificarPermisoUbicacion() }
    }

    // ── Botón 1: Abre Google Maps en la Plaza de Armas ─────────────────────
    private fun abrirMapaCajamarca() {
        val uri = Uri.parse(
            "geo:$LAT_CAJAMARCA,$LON_CAJAMARCA" +
                    "?q=$LAT_CAJAMARCA,$LON_CAJAMARCA(Plaza de Armas de Cajamarca)"
        )
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            // Fallback: abrir en navegador si no tiene Google Maps
            val webUri = Uri.parse("https://maps.google.com/?q=$LAT_CAJAMARCA,$LON_CAJAMARCA")
            startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    // ── Botón 2: Verifica permiso antes de mostrar ubicación ───────────────
    private fun verificarPermisoUbicacion() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            abrirMiUbicacion()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                PERMISO_UBICACION
            )
        }
    }

    // ── Callback: resultado del diálogo de permiso ─────────────────────────
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISO_UBICACION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                abrirMiUbicacion()
            } else {
                Toast.makeText(
                    this,
                    "Permiso denegado. No se puede mostrar tu ubicación.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ── Abre Google Maps mostrando la ubicación actual ─────────────────────
    private fun abrirMiUbicacion() {
        val uri = Uri.parse("geo:0,0?q=my+location")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
        }

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            val webUri = Uri.parse("https://maps.google.com/?layer=c")
            startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }
}