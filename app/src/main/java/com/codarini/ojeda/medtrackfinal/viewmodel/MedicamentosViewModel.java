package com.codarini.ojeda.medtrackfinal.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.codarini.ojeda.medtrackfinal.data.MedicacionRepository;
import com.codarini.ojeda.medtrackfinal.model.MedicamentoItem;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class MedicamentosViewModel extends ViewModel {

    private final MedicacionRepository repo = new MedicacionRepository();
    private ListenerRegistration listenerRegistration;

    private final MutableLiveData<List<MedicamentoItem>> _medicamentos =
            new MutableLiveData<>(new ArrayList<>());
    public LiveData<List<MedicamentoItem>> medicamentos = _medicamentos;

    private final MutableLiveData<String> _error = new MutableLiveData<>();
    public LiveData<String> error = _error;

    public void escucharPendientesDeHoy(String uid) {
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
        listenerRegistration = repo.escucharPendientesDeHoy(uid, new MedicacionRepository.MedicamentosCallback() {
            @Override
            public void onResult(List<MedicamentoItem> items) {
                _medicamentos.setValue(items);
            }

            @Override
            public void onError(String message) {
                _error.setValue(message);
            }
        });
    }

    public void borrarMedicamento(String uid, String medicamentoId, MedicacionRepository.DeleteCallback cb) {
        repo.borrarMedicamento(uid, medicamentoId, cb);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (listenerRegistration != null) {
            listenerRegistration.remove();
            listenerRegistration = null;
        }
    }
}
