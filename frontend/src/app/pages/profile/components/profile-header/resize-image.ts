/** Max size accepted by PUT /users/me for the decoded profile picture. */
export const PROFILE_PICTURE_MAX_BYTES = 200 * 1024;

const ACCEPTED_TYPES = ['image/jpeg', 'image/png', 'image/webp'];

/**
 * Loads an image file, crops it to a centered square, scales it down to
 * `size` px and returns it as a JPEG data URL, lowering the quality until it
 * fits in PROFILE_PICTURE_MAX_BYTES.
 */
export async function resizeProfilePicture(file: File, size = 320): Promise<string> {
  if (!ACCEPTED_TYPES.includes(file.type)) {
    throw new Error('Format non pris en charge (JPEG, PNG ou WebP uniquement).');
  }

  const bitmap = await loadImage(file);
  const side = Math.min(bitmap.width, bitmap.height);
  const target = Math.min(size, side);

  const canvas = document.createElement('canvas');
  canvas.width = target;
  canvas.height = target;
  const ctx = canvas.getContext('2d');
  if (!ctx) {
    throw new Error("Impossible de traiter l'image.");
  }
  // JPEG has no alpha: paint transparent areas white instead of black.
  ctx.fillStyle = '#ffffff';
  ctx.fillRect(0, 0, target, target);
  ctx.drawImage(
    bitmap,
    (bitmap.width - side) / 2,
    (bitmap.height - side) / 2,
    side,
    side,
    0,
    0,
    target,
    target,
  );

  for (const quality of [0.9, 0.8, 0.7, 0.6, 0.5]) {
    const dataUrl = canvas.toDataURL('image/jpeg', quality);
    if (decodedSize(dataUrl) <= PROFILE_PICTURE_MAX_BYTES) {
      return dataUrl;
    }
  }
  throw new Error("L'image est trop lourde, même après compression.");
}

function loadImage(file: File): Promise<HTMLImageElement> {
  return new Promise((resolve, reject) => {
    const url = URL.createObjectURL(file);
    const img = new Image();
    img.onload = () => {
      URL.revokeObjectURL(url);
      resolve(img);
    };
    img.onerror = () => {
      URL.revokeObjectURL(url);
      reject(new Error("Impossible de lire l'image."));
    };
    img.src = url;
  });
}

function decodedSize(dataUrl: string): number {
  const base64 = dataUrl.slice(dataUrl.indexOf(',') + 1);
  const padding = base64.endsWith('==') ? 2 : base64.endsWith('=') ? 1 : 0;
  return (base64.length * 3) / 4 - padding;
}
