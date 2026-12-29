package com.example.klinikios.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.klinikios.repositori.AplikasiKlinikiOS

// Mengambil objek aplikasi untuk mengakses container
fun CreationExtras.aplikasiKlinikiOS(): AplikasiKlinikiOS = (
        this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                as AplikasiKlinikiOS
        )

// Pembuat semua ViewModel
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { SplashViewModel(aplikasiKlinikiOS().container.repositoryAuth) }

        initializer { LoginViewModel(aplikasiKlinikiOS().container.repositoryAuth) }

        initializer { RegistrasiViewModel(aplikasiKlinikiOS().container.repositoryAuth) }

        initializer { ProfilViewModel(aplikasiKlinikiOS().container.repositoryAuth) }

        initializer { PerangkatViewModel(aplikasiKlinikiOS().container.repositoryPerangkat) }

        initializer { EntryPerangkatViewModel(aplikasiKlinikiOS().container.repositoryPerangkat) }

        initializer {
            EditPerangkatViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryPerangkat
            )
        }

        initializer { LayananViewModel(aplikasiKlinikiOS().container.repositoryLayanan) }

        initializer { EntryLayananViewModel(aplikasiKlinikiOS().container.repositoryLayanan) }

        initializer {
            EditLayananViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryLayanan
            )
        }

        initializer {
            SparepartViewModel(
                aplikasiKlinikiOS().container.repositorySparepart,
                aplikasiKlinikiOS().container.repositoryPerangkat,
                aplikasiKlinikiOS().container.repositoryLayanan
            )
        }

        initializer {
            EntrySparepartViewModel(
                aplikasiKlinikiOS().container.repositorySparepart,
                aplikasiKlinikiOS().container.repositoryPerangkat,
                aplikasiKlinikiOS().container.repositoryLayanan
            )
        }

        initializer {
            EditSparepartViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositorySparepart,
                aplikasiKlinikiOS().container.repositoryPerangkat,
                aplikasiKlinikiOS().container.repositoryLayanan
            )
        }

        initializer {
            PengaduanSayaViewModel(
                aplikasiKlinikiOS().container.repositoryPengaduan,
                aplikasiKlinikiOS().container.repositoryAuth
            )
        }

        initializer {
            EntryPengaduanViewModel(
                aplikasiKlinikiOS().container.repositoryPengaduan,
                aplikasiKlinikiOS().container.repositoryPerangkat
            )
        }

        initializer {
            EditPengaduanViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryPengaduan,
                aplikasiKlinikiOS().container.repositoryPerangkat
            )
        }

        initializer {
            DetailPengaduanViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryPengaduan
            )
        }

        initializer { DashboardPengaduanViewModel(aplikasiKlinikiOS().container.repositoryPengaduan) }

        initializer {
            AnalisisPengaduanViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryPengaduan,
                aplikasiKlinikiOS().container.repositoryLayanan
            )
        }

        initializer {
            TerbitkanInvoiceViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryPengaduan,
                aplikasiKlinikiOS().container.repositoryInvoice
            )
        }

        initializer { InvoiceViewModel(aplikasiKlinikiOS().container.repositoryInvoice) }

        initializer {
            DetailInvoiceViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryInvoice
            )
        }

        initializer {
            UbahInvoiceViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryInvoice
            )
        }

        initializer {
            InvoicePelangganViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryInvoice,
                aplikasiKlinikiOS().container.repositoryInvoiceTersimpan
            )
        }

        initializer { InvoiceTersimpanViewModel(aplikasiKlinikiOS().container.repositoryInvoiceTersimpan) }

        initializer {
            DetailInvoiceTersimpanViewModel(
                createSavedStateHandle(),
                aplikasiKlinikiOS().container.repositoryInvoiceTersimpan
            )
        }
    }
}