package com.codarini.ojeda.medtrackfinal.ui.medicamentos;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.codarini.ojeda.medtrackfinal.R;
import com.codarini.ojeda.medtrackfinal.data.MedicacionRepository;
import com.codarini.ojeda.medtrackfinal.utils.MedicacionAlarmSheduler.MedicacionAlarmScheduler;
import com.codarini.ojeda.medtrackfinal.viewmodel.MedicamentosViewModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MedicamentosFragment extends Fragment implements MedicamentosActions {

    private MedicamentosViewModel vm;
    private MedicamentosAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_medicamentos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rv = view.findViewById(R.id.rv_medicamentos);
        TextView tvEmpty = view.findViewById(R.id.tv_empty);

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));

        vm = new ViewModelProvider(this).get(MedicamentosViewModel.class);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            return;
        }
        String uid = currentUser.getUid();

        adapter = new MedicamentosAdapter(requireContext(), medicamento -> {
            if (medicamento == null || medicamento.id == null) return;
            Context appCtx = requireContext().getApplicationContext();
            vm.borrarMedicamento(uid, medicamento.id, new MedicacionRepository.DeleteCallback() {
                @Override
                public void onSuccess() {
                    MedicacionAlarmScheduler.cancel(appCtx, medicamento.id.hashCode());
                    Toast.makeText(appCtx, "Medicamento borrado", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(appCtx, message, Toast.LENGTH_SHORT).show();
                }
            });
        });
        rv.setAdapter(adapter);

        vm.medicamentos.observe(getViewLifecycleOwner(), items -> {
            adapter.setItems(items);

            boolean empty = (items == null || items.isEmpty());
            tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
            rv.setVisibility(empty ? View.GONE : View.VISIBLE);
        });

        vm.error.observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty() && getContext() != null) {
                Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
            }
        });

        vm.escucharPendientesDeHoy(uid);
    }

    @Override
    public void onAgregarMedicamento() {
        if (!isAdded()) return;
        new AddMedicamentoBottomSheet().show(getParentFragmentManager(), "addMe");
    }
}