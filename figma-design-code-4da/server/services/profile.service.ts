import { eq } from "drizzle-orm";
import { getDb, schema } from "../db";
import { ApiException } from "../common/api-error";
import type { Actor } from "../security/session";
import { toAuthUserDto } from "./auth.service";

export interface ProfilePatchInput {
  fullName?: string;
  email?: string;
  phone?: string;
  department?: string;
}

/**
 * Cập nhật hồ sơ cá nhân của chính actor đang đăng nhập.
 * Dùng chung cho `PUT /api/v1/auth/profile` (SRS) và
 * `PATCH /api/v1/users/me/profile` (đường dẫn tương thích cũ).
 */
export async function updateOwnProfile(
  actor: Actor,
  body: ProfilePatchInput,
): Promise<{ user: Awaited<ReturnType<typeof toAuthUserDto>> }> {
  const db = getDb();
  const [updated] = await db
    .update(schema.users)
    .set({
      fullName: body.fullName?.trim() || actor.fullName,
      email: body.email?.trim().toLowerCase() || actor.email,
      phone: body.phone !== undefined ? String(body.phone) : actor.phone,
      department:
        body.department !== undefined ? String(body.department) : actor.department,
      updatedAt: new Date().toISOString(),
    })
    .where(eq(schema.users.id, actor.userId))
    .returning();

  if (!updated) {
    throw new ApiException(500, "INTERNAL_ERROR", "Failed to update profile.");
  }

  return { user: await toAuthUserDto(updated) };
}
