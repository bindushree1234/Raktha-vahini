package com.raktavahini.ui.results

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.raktavahini.R
import com.raktavahini.databinding.ItemDonorCardBinding
import com.raktavahini.model.Donor

class DonorAdapter(
    private var donors: List<Donor> = emptyList()
) : RecyclerView.Adapter<DonorAdapter.DonorViewHolder>() {

    private var lastPosition = -1

    fun updateDonors(newDonors: List<Donor>) {
        donors = newDonors
        lastPosition = -1
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonorViewHolder {
        val binding = ItemDonorCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DonorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DonorViewHolder, position: Int) {
        holder.bind(donors[position])
        setAnimation(holder.itemView, position)
    }

    override fun getItemCount(): Int = donors.size

    private fun setAnimation(view: View, position: Int) {
        if (position > lastPosition) {
            view.alpha = 0f
            view.translationY = 50f
            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(350)
                .setStartDelay((position * 60).toLong())
                .start()
            lastPosition = position
        }
    }

    inner class DonorViewHolder(
        private val binding: ItemDonorCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(donor: Donor) {
            binding.tvDonorName.text = donor.name
            binding.tvBloodGroup.text = donor.bloodGroup
            binding.tvLocation.text = donor.location ?: "Unknown location"

            // Distance
            if (donor.distanceKm != null) {
                binding.tvDistance.text = String.format("%.1f km away", donor.distanceKm)
                binding.tvDistance.visibility = View.VISIBLE
            } else {
                binding.tvDistance.visibility = View.GONE
            }

            // Eligibility badge
            binding.tvEligible.visibility = View.VISIBLE

            // Call button — uses ACTION_DIAL (privacy: does NOT auto-call)
            binding.btnCall.setOnClickListener {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:${donor.phone}")
                }
                it.context.startActivity(intent)
            }
        }
    }
}
