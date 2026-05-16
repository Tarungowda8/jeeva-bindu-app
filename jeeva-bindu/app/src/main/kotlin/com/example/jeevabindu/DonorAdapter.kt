// /app/src/main/kotlin/com/example/jeevabindu/DonorAdapter.kt
class DonorAdapter(private val donors: List<Donor>) : RecyclerView.Adapter<DonorAdapter.DonorViewHolder>() {

    class DonorViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvDonorName)
        val location: TextView = view.findViewById(R.id.tvDonorLocation)
        val bloodGroup: TextView = view.findViewById(R.id.tvBloodGroup)
        val status: TextView = view.findViewById(R.id.tvStatus) // Set Green for "Available"
        val btnCall: ImageButton = view.findViewById(R.id.btnCallDonor)
    }

    override fun onBindViewHolder(holder: DonorViewHolder, position: Int) {
        val donor = donors[position]
        holder.name.text = donor.name
        holder.bloodGroup.text = donor.group
        
        holder.btnCall.setOnClickListener {
            // Simple Action: Trigger phone dialer
            val dialIntent = Intent(Intent.ACTION_DIAL)
            dialIntent.data = Uri.parse("tel:${donor.phoneNumber}")
            holder.itemView.context.startActivity(dialIntent)
        }
    }
}