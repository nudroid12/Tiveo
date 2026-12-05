package com.tiveo.mobile.core.extensions

import com.tiveo.shared.core.extensions.primaryAddonCategory as sharedPrimaryAddonCategory

/** Mobile compatibility aliases for the canonical shared extension domain. */
typealias ExtensionKind = com.tiveo.shared.core.extensions.ExtensionKind
typealias ExtensionHealth = com.tiveo.shared.core.extensions.ExtensionHealth
typealias AddonCategory = com.tiveo.shared.core.extensions.AddonCategory
typealias CatalogExtraDescriptor = com.tiveo.shared.core.extensions.CatalogExtraDescriptor
typealias CatalogDescriptor = com.tiveo.shared.core.extensions.CatalogDescriptor
typealias ExtensionDescriptor = com.tiveo.shared.core.extensions.ExtensionDescriptor

fun ExtensionDescriptor.primaryAddonCategory(): AddonCategory =
    this.sharedPrimaryAddonCategory()
