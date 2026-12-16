package com.example.paper_tracker_project_487.data.model

import androidx.annotation.StringRes
import com.example.paper_tracker_project_487.R

// Top-level field of a research area, e.g. cs.CV and cs.LG are both Computer Science
enum class ResearchGroup(@StringRes val label: Int) {
    COMPUTER_SCIENCE(R.string.group_computer_science),
    MATHEMATICS(R.string.group_mathematics),
    STATISTICS(R.string.group_statistics),
    PHYSICS(R.string.group_physics),
    BIOLOGY(R.string.group_biology),
    ECONOMICS(R.string.group_economics),
    ENGINEERING(R.string.group_engineering),
    OTHER(R.string.group_other)
}

// Turns an arXiv category code (e.g. "cs.CV") into a readable research area.
// The names are string resources, so they are not hard-coded and can be translated.
enum class ResearchArea(
    val code: String,
    @StringRes val label: Int,
    val group: ResearchGroup
) {
    // Computer Science
    AI("cs.AI", R.string.area_cs_ai, ResearchGroup.COMPUTER_SCIENCE),
    COMPUTATIONAL_ENGINEERING("cs.CE", R.string.area_cs_ce, ResearchGroup.COMPUTER_SCIENCE),
    LANGUAGE("cs.CL", R.string.area_cs_cl, ResearchGroup.COMPUTER_SCIENCE),
    SECURITY("cs.CR", R.string.area_cs_cr, ResearchGroup.COMPUTER_SCIENCE),
    VISION("cs.CV", R.string.area_cs_cv, ResearchGroup.COMPUTER_SCIENCE),
    SOCIETY("cs.CY", R.string.area_cs_cy, ResearchGroup.COMPUTER_SCIENCE),
    DISTRIBUTED("cs.DC", R.string.area_cs_dc, ResearchGroup.COMPUTER_SCIENCE),
    EMERGING_TECH("cs.ET", R.string.area_cs_et, ResearchGroup.COMPUTER_SCIENCE),
    HCI("cs.HC", R.string.area_cs_hc, ResearchGroup.COMPUTER_SCIENCE),
    INFORMATION_RETRIEVAL("cs.IR", R.string.area_cs_ir, ResearchGroup.COMPUTER_SCIENCE),
    MACHINE_LEARNING("cs.LG", R.string.area_cs_lg, ResearchGroup.COMPUTER_SCIENCE),
    MULTIAGENT("cs.MA", R.string.area_cs_ma, ResearchGroup.COMPUTER_SCIENCE),
    NEURAL_COMPUTING("cs.NE", R.string.area_cs_ne, ResearchGroup.COMPUTER_SCIENCE),
    NETWORKING("cs.NI", R.string.area_cs_ni, ResearchGroup.COMPUTER_SCIENCE),
    PERFORMANCE("cs.PF", R.string.area_cs_pf, ResearchGroup.COMPUTER_SCIENCE),
    ROBOTICS("cs.RO", R.string.area_cs_ro, ResearchGroup.COMPUTER_SCIENCE),
    SOUND("cs.SD", R.string.area_cs_sd, ResearchGroup.COMPUTER_SCIENCE),
    SOFTWARE_ENGINEERING("cs.SE", R.string.area_cs_se, ResearchGroup.COMPUTER_SCIENCE),

    // Mathematics
    DYNAMICAL_SYSTEMS("math.DS", R.string.area_math_ds, ResearchGroup.MATHEMATICS),
    PROBABILITY("math.PR", R.string.area_math_pr, ResearchGroup.MATHEMATICS),
    STATISTICS_THEORY("math.ST", R.string.area_math_st, ResearchGroup.MATHEMATICS),
    MATHEMATICAL_PHYSICS("math-ph", R.string.area_math_ph, ResearchGroup.MATHEMATICS),

    // Statistics
    STAT_COMPUTATION("stat.CO", R.string.area_stat_co, ResearchGroup.STATISTICS),
    STAT_METHODOLOGY("stat.ME", R.string.area_stat_me, ResearchGroup.STATISTICS),
    STAT_ML("stat.ML", R.string.area_stat_ml, ResearchGroup.STATISTICS),

    // Physics
    DISORDERED_SYSTEMS("cond-mat.dis-nn", R.string.area_cond_mat_dis_nn, ResearchGroup.PHYSICS),
    MATERIALS("cond-mat.mtrl-sci", R.string.area_cond_mat_mtrl_sci, ResearchGroup.PHYSICS),
    STAT_MECHANICS("cond-mat.stat-mech", R.string.area_cond_mat_stat_mech, ResearchGroup.PHYSICS),
    PARTICLE_EXPERIMENT("hep-ex", R.string.area_hep_ex, ResearchGroup.PHYSICS),
    APPLIED_PHYSICS("physics.app-ph", R.string.area_physics_app_ph, ResearchGroup.PHYSICS),
    BIOLOGICAL_PHYSICS("physics.bio-ph", R.string.area_physics_bio_ph, ResearchGroup.PHYSICS),
    COMPUTATIONAL_PHYSICS("physics.comp-ph", R.string.area_physics_comp_ph, ResearchGroup.PHYSICS),
    DATA_ANALYSIS("physics.data-an", R.string.area_physics_data_an, ResearchGroup.PHYSICS),
    INSTRUMENTATION("physics.ins-det", R.string.area_physics_ins_det, ResearchGroup.PHYSICS),
    OPTICS("physics.optics", R.string.area_physics_optics, ResearchGroup.PHYSICS),
    QUANTUM("quant-ph", R.string.area_quant_ph, ResearchGroup.PHYSICS),

    // Biology
    MOLECULAR_NETWORKS("q-bio.MN", R.string.area_q_bio_mn, ResearchGroup.BIOLOGY),
    NEUROSCIENCE("q-bio.NC", R.string.area_q_bio_nc, ResearchGroup.BIOLOGY),
    POPULATIONS("q-bio.PE", R.string.area_q_bio_pe, ResearchGroup.BIOLOGY),

    // Economics
    ECONOMETRICS("econ.EM", R.string.area_econ_em, ResearchGroup.ECONOMICS),
    ECONOMIC_THEORY("econ.TH", R.string.area_econ_th, ResearchGroup.ECONOMICS),

    // Engineering
    SIGNAL_PROCESSING("eess.SP", R.string.area_eess_sp, ResearchGroup.ENGINEERING),

    // Any code that is not in the list above
    OTHER("", R.string.area_other, ResearchGroup.OTHER);

    companion object {
        // Looks up a code once and keeps the answer in a map, so rows can call it on every bind
        private val byCode: Map<String, ResearchArea> = entries.associateBy { it.code }

        fun fromCode(code: String): ResearchArea = byCode[code] ?: OTHER
    }
}
