package com.techcrushers.nishpachhya.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FileType {
    TRANSCRIPT("transcripts"),
    VISA_PROOF("visa-proofs"),
    PAN_DOC("pan-docs"),
    MOE_DOC("moe-docs"),
    GUIDANCE_VIDEO("guidance-videos"),
    PROFILE_PICTURE("profile-pictures"),
    OTHER("others");

    private final String folderName;
}
