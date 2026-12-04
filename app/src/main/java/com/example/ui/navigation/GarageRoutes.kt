package com.example.ui.navigation

object GarageRoutes {
    const val HOME = "home"
    const val CUSTOMERS = "customers"
    const val VEHICLES = "vehicles"
    const val INVENTORY = "inventory"
    const val MORE = "more"

    const val GLOBAL_SEARCH = "global_search"

    const val CUSTOMER_FORM = "customer_form?customerId={customerId}"
    fun customerForm(customerId: Long = 0L) = "customer_form?customerId=$customerId"

    const val CUSTOMER_PROFILE = "customer_profile/{customerId}"
    fun customerProfile(customerId: Long) = "customer_profile/$customerId"

    const val VEHICLE_FORM = "vehicle_form?vehicleId={vehicleId}&customerId={customerId}"
    fun vehicleForm(vehicleId: Long = 0L, customerId: Long = 0L) =
        "vehicle_form?vehicleId=$vehicleId&customerId=$customerId"

    const val VEHICLE_DETAIL = "vehicle_detail/{vehicleId}"
    fun vehicleDetail(vehicleId: Long) = "vehicle_detail/$vehicleId"

    const val SERVICES_LIST = "services_list"
    const val SERVICE_FORM = "service_form?serviceId={serviceId}&vehicleId={vehicleId}"
    fun serviceForm(serviceId: Long = 0L, vehicleId: Long = 0L) =
        "service_form?serviceId=$serviceId&vehicleId=$vehicleId"

    const val INVOICES_LIST = "invoices_list?filter={filter}"
    fun invoicesList(filter: String = "ALL") = "invoices_list?filter=$filter"

    const val CREATE_INVOICE = "create_invoice?vehicleId={vehicleId}&serviceId={serviceId}"
    fun createInvoice(vehicleId: Long = 0L, serviceId: Long = 0L) =
        "create_invoice?vehicleId=$vehicleId&serviceId=$serviceId"

    const val INVOICE_DETAIL = "invoice_detail/{invoiceId}"
    fun invoiceDetail(invoiceId: Long) = "invoice_detail/$invoiceId"

    const val REPORTS = "reports"
    const val SETTINGS = "settings"

    val topLevelRoutes = setOf(HOME, CUSTOMERS, VEHICLES, INVENTORY, MORE)
}
