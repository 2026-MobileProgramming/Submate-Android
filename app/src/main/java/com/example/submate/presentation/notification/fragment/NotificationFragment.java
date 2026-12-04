package com.example.submate.presentation.notification.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.submate.R;
import com.example.submate.presentation.common.view.SubmateToast;
import com.example.submate.presentation.notification.adapter.NotificationAdapter;
import com.example.submate.presentation.notification.viewmodel.NotificationViewModel;
import com.example.submate.presentation.subscribelist.activity.MainActivity;
import dagger.hilt.android.AndroidEntryPoint;

/** 헤더의 알림 버튼을 누르면 보이는 알림 화면 */
@AndroidEntryPoint
public class NotificationFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.notification, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        NotificationViewModel viewModel = new ViewModelProvider(this).get(NotificationViewModel.class);
        MainActivity activity = (MainActivity) requireActivity();

        NotificationAdapter adapter = new NotificationAdapter(item -> {
            viewModel.markRead(item);
            activity.openCalendar(item.getTargetEpochDay());
        });
        RecyclerView recyclerView = view.findViewById(R.id.notification_list);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        View emptyView = view.findViewById(R.id.notification_empty);
        viewModel.getNotifications().observe(getViewLifecycleOwner(), list -> {
            adapter.submitList(list);
            emptyView.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null) {
                SubmateToast.show(requireActivity(), message);
                viewModel.clearErrorMessage();
            }
        });

        view.findViewById(R.id.notification_header_back).setOnClickListener(v -> activity.closeNotifications());
        view.findViewById(R.id.notification_read_all).setOnClickListener(v -> viewModel.markAllRead());
    }
}
