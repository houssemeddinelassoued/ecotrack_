package com.ecotrack.domain.asset;

import java.util.List;

public interface ITAssetRepository {

    ITAsset save(ITAsset asset);

    List<ITAsset> findByCompanyId(Integer companyId);
}