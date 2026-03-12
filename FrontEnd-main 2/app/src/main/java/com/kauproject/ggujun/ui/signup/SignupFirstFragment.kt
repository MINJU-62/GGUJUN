package com.kauproject.ggujun.ui.signup

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.text.method.PasswordTransformationMethod
import android.util.Log
import android.view.View
import android.widget.*
import androidx.core.content.ContextCompat
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.FragmentSignupFirstBinding

class SignupFirstFragment : BaseFragment<FragmentSignupFirstBinding>(FragmentSignupFirstBinding::inflate) {

    private lateinit var etName: EditText
    private lateinit var etId: EditText
    private lateinit var etPassword: EditText
    private lateinit var etPasswordConfirm: EditText
    private lateinit var btnNext: Button
    private lateinit var llError: LinearLayout
    private lateinit var tvPasswordError: TextView
    private lateinit var ibtnTermsOfUse: ImageButton

    private var isTermsAccepted = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ibtnTermsOfUse = binding.ibtnTermsOfUse
        etName = binding.etSignupName
        etId = binding.etSignupId
        etPassword = binding.etSignupPassword
        etPasswordConfirm = binding.etSignupPasswordConfirm
        btnNext = binding.btnNext
        llError = binding.llSignupError
        tvPasswordError = binding.tvSignupPasswordRule

        etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
        etPasswordConfirm.transformationMethod = PasswordTransformationMethod.getInstance()

        ibtnTermsOfUse.setOnClickListener {
            isTermsAccepted = !isTermsAccepted

            if (isTermsAccepted) {
                ibtnTermsOfUse.setImageResource(R.drawable.btn_circle_checked)
            } else {
                ibtnTermsOfUse.setImageResource(R.drawable.btn_circle_unchecked)
            }
            validateInputs()
        }

        binding.tvTerms.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://fourth-bangle-533.notion.site/grennsnail-policy-terms?source=copy_link"))
            startActivity(intent)
        }

        btnNext.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.Gray3))
        btnNext.isEnabled = false

        val textWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) = validateInputs()
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        etName.addTextChangedListener(textWatcher)
        etId.addTextChangedListener(textWatcher)
        etPassword.addTextChangedListener(textWatcher)
        etPasswordConfirm.addTextChangedListener(textWatcher)

        btnNext.setOnClickListener {

            if (etPassword.text.toString() != etPasswordConfirm.text.toString()) {
                Toast.makeText(context, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                llError.visibility = View.VISIBLE
                btnNext.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.Gray3))
            } else {
                llError.visibility = View.GONE
                navigateToSignupSecondFragment()
            }
        }
    }

    private fun validateInputs() {
        val allFilled = etName.text.isNotEmpty() &&
                etId.text.isNotEmpty() &&
                etPassword.text.isNotEmpty() &&
                etPasswordConfirm.text.isNotEmpty()&&
                isTermsAccepted

        val passwordValid = isValidPassword(etPassword.text.toString())

        tvPasswordError.visibility = if (passwordValid) View.GONE else View.VISIBLE

        if (allFilled && passwordValid) {
            btnNext.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.Primary_Green_1))
            btnNext.isEnabled = true
        } else {
            btnNext.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.Gray3))
            btnNext.isEnabled = false
        }
    }

    private fun isValidPassword(password: String): Boolean {
        val pattern = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{8,}$"
        return password.matches(pattern.toRegex())
    }

    private fun navigateToSignupSecondFragment() {
        val bundle = Bundle().apply {
            putString("username", etId.text.toString().trim())
            putString("password", etPassword.text.toString().trim())
            putString("passwordConfirm", etPasswordConfirm.text.toString().trim())
            putString("name", etName.text.toString().trim())
        }

        val fragment = SignupSecondFragment().apply {
            arguments = bundle
        }

        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.signup_container, fragment)
            .addToBackStack(null)
            .commitAllowingStateLoss()
    }
}
