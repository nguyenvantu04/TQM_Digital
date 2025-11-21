package com.example.tqm_digital.admin.fragments;

import static android.app.Activity.RESULT_OK;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tqm_digital.R;
import com.example.tqm_digital.admin.adapter.UserManagerAdapter;
import com.example.tqm_digital.admin.view_models.UserManagerViewModel;
import com.example.tqm_digital.common.database.repositories.UserRepository;
import com.example.tqm_digital.common.models.User;
import com.example.tqm_digital.databinding.FragmentManagerUserBinding;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UserManagerFragment extends Fragment {
    private RecyclerView usersRecyclerView;
    private Uri selectedImageUri;
    private UserRepository userRepository;
    private UserManagerAdapter userAdapter;
    private TextInputEditText searchEditText;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private List<User> userList = new ArrayList<>();
    private ImageView activeAvatarImageView;
    private UserManagerViewModel userManagerViewModel;

    private FragmentManagerUserBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        userManagerViewModel =
                new ViewModelProvider(this).get(UserManagerViewModel.class);

        binding = FragmentManagerUserBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        usersRecyclerView = binding.usersRecyclerView;
        searchEditText = binding.searchEditText;
        userRepository = new UserRepository(requireActivity().getApplication());

        setupRecyclerView();

        FloatingActionButton fabAddUser = binding.fabAddUser;
        fabAddUser.setOnClickListener(v -> showAddUserDialog());

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        if (selectedImageUri != null && activeAvatarImageView != null) {
                            activeAvatarImageView.setImageURI(selectedImageUri);
                        }
                    }
                });

        loadUsers();
        setupSearch();

        return root;
    }

    private void setupRecyclerView() {
        usersRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        usersRecyclerView.addItemDecoration(new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL));
        userAdapter = new UserManagerAdapter(userList,
                position -> {
                    User user = userAdapter.getUserAt(position);
                    showEditUserDialog(user);
                },
                position -> {
                    User user = userAdapter.getUserAt(position);
                    showDeleteConfirmationDialog(user);
                }
        );
        usersRecyclerView.setAdapter(userAdapter);
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                userAdapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadUsers() {
        userManagerViewModel.getAllUsers().observe(getViewLifecycleOwner(), users -> {
            if (users != null) {
                userList = users;
                userAdapter.setUsers(users);
                updateEmptyState(users);
            }
        });
    }
    
    private void updateEmptyState(List<User> users) {
        if (users == null || users.isEmpty()) {
            binding.usersRecyclerView.setVisibility(View.GONE);
            binding.emptyStateView.setVisibility(View.VISIBLE);
        } else {
            binding.usersRecyclerView.setVisibility(View.VISIBLE);
            binding.emptyStateView.setVisibility(View.GONE);
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void showEditUserDialog(User user) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_user, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView);

        ImageView imgAvatar = dialogView.findViewById(R.id.imgAvatar);
        ImageButton btnAddPhoto = dialogView.findViewById(R.id.btnAddPhoto);
        EditText edName = dialogView.findViewById(R.id.edName);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etBirthday = dialogView.findViewById(R.id.etDate);
        EditText etGender = dialogView.findViewById(R.id.etGender);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);
        EditText etAddress = dialogView.findViewById(R.id.etAddress);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnUpdate = dialogView.findViewById(R.id.btnUpdate);

        activeAvatarImageView = imgAvatar;
        if (user.getAvatarUrl() != null) {
            try {
                imgAvatar.setImageURI(Uri.parse(user.getAvatarUrl()));
            } catch (Exception e) {
                Log.e("UserManagerFragment", "Error loading avatar: " + e.getMessage());
            }
        }
        
        edName.setText(user.getFullName() != null ? user.getFullName() : "");
        etEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        if (user.getDob() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            etBirthday.setText(sdf.format(user.getDob()));
        }
        etGender.setText(user.getMale() != null ? (user.getMale() ? "Nam" : "Nữ") : "Khác");
        etPhone.setText(user.getPhone() != null ? user.getPhone() : "");
        etAddress.setText(user.getCity() != null ? user.getCity() : "");

        AlertDialog dialog = builder.create();

        btnAddPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });
        
        etBirthday.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    requireContext(),
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        etBirthday.setText(selectedDate);
                    },
                    year, month, day);
            datePickerDialog.show();
        });

        btnCancel.setOnClickListener(v -> {
            activeAvatarImageView = null;
            dialog.dismiss();
        });

        btnUpdate.setOnClickListener(v -> {
            if (!validateEditInput(edName, etEmail, etPhone)) {
                return;
            }

            User updatedUser = new User();
            updatedUser.setId((int)user.getId());
            updatedUser.setFullName(edName.getText().toString().trim());
            updatedUser.setEmail(etEmail.getText().toString().trim());
            updatedUser.setPasswordHash(user.getPasswordHash());
            updatedUser.setRole(user.getRole());
            updatedUser.setAvatarUrl(selectedImageUri != null ? selectedImageUri.toString() : user.getAvatarUrl());

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                String birthdayStr = etBirthday.getText().toString().trim();
                if (!birthdayStr.isEmpty()) {
                    Date dob = sdf.parse(birthdayStr);
                    updatedUser.setDob(dob);
                } else {
                    updatedUser.setDob(null);
                }
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Ngày sinh không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }

            String genderStr = etGender.getText().toString().trim();
            if (genderStr.equalsIgnoreCase("Nam")) {
                updatedUser.setMale(true);
            } else if (genderStr.equalsIgnoreCase("Nữ")) {
                updatedUser.setMale(false);
            } else {
                updatedUser.setMale(null);
            }

            updatedUser.setPhone(etPhone.getText().toString().trim());
            updatedUser.setCity(etAddress.getText().toString().trim());

            userRepository.updateUser(updatedUser, new UserRepository.UpdateCallback() {
                @Override
                public void onSuccess() {
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "Cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        activeAvatarImageView = null;
                        loadUsers();
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "Lỗi: " + errorMessage, Toast.LENGTH_SHORT).show();
                    });
                }
            });
        });

        dialog.show();
    }
    
    private boolean validateEditInput(EditText edName, EditText etEmail, EditText etPhone) {
        if (edName.getText().toString().trim().isEmpty()) {
            edName.setError("Vui lòng nhập họ tên");
            return false;
        }
        if (etEmail.getText().toString().trim().isEmpty()) {
            etEmail.setError("Vui lòng nhập email");
            return false;
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(etEmail.getText().toString().trim()).matches()) {
            etEmail.setError("Email không hợp lệ");
            return false;
        }
        if (etPhone.getText().toString().trim().length() < 10) {
            etPhone.setError("Số điện thoại không hợp lệ");
            return false;
        }
        return true;
    }
    
    private void showAddUserDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_user, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView);

        EditText etUsername = dialogView.findViewById(R.id.etUsername);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etPassword = dialogView.findViewById(R.id.etPassword);
        Spinner spinnerRole = dialogView.findViewById(R.id.spinnerRole);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.btnSave);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.user_roles, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(adapter);

        AlertDialog dialog = builder.create();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            User newUser = new User();
            newUser.setFullName(username);
            newUser.setEmail(email);
            newUser.setPasswordHash(password); // Note: Should be hashed
            String role = spinnerRole.getSelectedItem().toString();
            newUser.setRole(role);

            userRepository.registerUser(newUser, new UserRepository.RegistrationCallback() {
                @Override
                public void onSuccess() {
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Thêm người dùng thành công", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadUsers();
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    requireActivity().runOnUiThread(() -> {
                         if (errorMessage.equals("Email đã được đăng ký")) {
                            etEmail.setError(errorMessage);
                            etEmail.requestFocus();
                        } else {
                            Toast.makeText(requireActivity(), errorMessage, Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            });
        });

        dialog.show();
    }
    
    private void showDeleteConfirmationDialog(User user) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa người dùng")
                .setMessage("Bạn có chắc chắn muốn xóa " + user.getFullName() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    userRepository.deleteUser(user, new UserRepository.DeleteCallback() {
                        @Override
                        public void onSuccess() {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireActivity(), "Đã xóa người dùng", Toast.LENGTH_SHORT).show();
                                loadUsers(); // Reload the list
                            });
                        }

                        @Override
                        public void onError(String errorMessage) {
                            requireActivity().runOnUiThread(() ->
                                    Toast.makeText(requireActivity(), errorMessage, Toast.LENGTH_SHORT).show()
                            );
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}